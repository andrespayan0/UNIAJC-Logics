package edu.uniajc.logistics.pedido;

import edu.uniajc.logistics.estado.ContextoPedido;
import edu.uniajc.logistics.estado.EstadoPedido;
import edu.uniajc.logistics.estado.EstadoPendiente;
import edu.uniajc.logistics.estrategia.DatosEnvio;
import edu.uniajc.logistics.estrategia.EstrategiaEnvio;
import edu.uniajc.logistics.evento.EventoCambioEstado;
import edu.uniajc.logistics.evento.PublicadorEventos;
import edu.uniajc.logistics.modelo.Direccion;
import edu.uniajc.logistics.modelo.ItemPedido;
import edu.uniajc.logistics.modelo.NombreEstado;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Contexto de los patrones State y Strategy y sujeto de Observer.
 * No contiene ningún if/switch sobre el estado ni sobre el tipo de envío: delega en
 * {@link EstadoPedido} y en {@link EstrategiaEnvio}.
 */
public class Pedido {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final String id;
    private final String clienteId;
    private final List<ItemPedido> items;
    private final PublicadorEventos publicador;
    private final Clock reloj;

    private Direccion destino;
    private EstrategiaEnvio estrategiaEnvio;
    private BigDecimal descuentoPorcentaje = BigDecimal.ZERO;
    private EstadoPedido estado = EstadoPendiente.INSTANCE;
    private String motivoRechazo;

    /** Los estados solo ven esta vista: nadie fuera de la clase puede forzar una transición. */
    private final ContextoPedido contexto = new ContextoPedido() {
        @Override
        public String id() {
            return id;
        }

        @Override
        public void transicionarA(EstadoPedido nuevoEstado) {
            cambiarEstado(nuevoEstado);
        }
    };

    public Pedido(String id, String clienteId, List<ItemPedido> items, Direccion destino,
                  EstrategiaEnvio estrategiaEnvio, PublicadorEventos publicador) {
        this(id, clienteId, items, destino, estrategiaEnvio, publicador, Clock.systemUTC());
    }

    public Pedido(String id, String clienteId, List<ItemPedido> items, Direccion destino,
                  EstrategiaEnvio estrategiaEnvio, PublicadorEventos publicador, Clock reloj) {
        this.id = Objects.requireNonNull(id, "id");
        this.clienteId = Objects.requireNonNull(clienteId, "clienteId");
        this.items = List.copyOf(items);
        this.destino = Objects.requireNonNull(destino, "destino");
        this.estrategiaEnvio = Objects.requireNonNull(estrategiaEnvio, "estrategiaEnvio");
        this.publicador = Objects.requireNonNull(publicador, "publicador");
        this.reloj = Objects.requireNonNull(reloj, "reloj");
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("Un pedido requiere al menos un ítem");
        }
    }

    // ---------------------------------------------------------------- ciclo de vida (State)

    public void pagar() {
        estado.pagar(contexto);
    }

    public void preparar() {
        estado.preparar(contexto);
    }

    public void enviar() {
        estado.enviar(contexto);
    }

    public void entregar() {
        estado.entregar(contexto);
    }

    public void cancelar() {
        estado.cancelar(contexto);
    }

    /** Cancela el pedido registrando el motivo exacto del rechazo de la cadena de validación. */
    public void rechazar(String motivo) {
        cancelar();
        this.motivoRechazo = motivo;
    }

    // ---------------------------------------------------------------- Strategy

    /** Solo antes del pago; el total se recalcula automáticamente porque se deriva de la estrategia vigente. */
    public void cambiarEstrategiaEnvio(EstrategiaEnvio nuevaEstrategia) {
        estado.verificarCambioDeEnvio(contexto);
        this.estrategiaEnvio = Objects.requireNonNull(nuevaEstrategia, "estrategia");
    }

    // ---------------------------------------------------------------- operaciones administrativas (Command)

    public void aplicarDescuento(BigDecimal porcentaje) {
        estado.verificarModificacionAdministrativa(contexto);
        Objects.requireNonNull(porcentaje, "porcentaje");
        if (porcentaje.signum() < 0 || porcentaje.compareTo(CIEN) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100: " + porcentaje);
        }
        this.descuentoPorcentaje = porcentaje;
    }

    public void cambiarDireccion(Direccion nuevoDestino) {
        estado.verificarModificacionAdministrativa(contexto);
        this.destino = Objects.requireNonNull(nuevoDestino, "destino");
    }

    // ---------------------------------------------------------------- consultas

    public String id() {
        return id;
    }

    public String clienteId() {
        return clienteId;
    }

    public List<ItemPedido> items() {
        return items;
    }

    public Direccion destino() {
        return destino;
    }

    public NombreEstado estadoActual() {
        return estado.nombre();
    }

    public EstrategiaEnvio estrategiaEnvio() {
        return estrategiaEnvio;
    }

    public BigDecimal descuentoPorcentaje() {
        return descuentoPorcentaje;
    }

    public Optional<String> motivoRechazo() {
        return Optional.ofNullable(motivoRechazo);
    }

    public BigDecimal pesoTotalKg() {
        return items.stream().map(ItemPedido::pesoTotalKg).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal subtotal() {
        return items.stream().map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal montoDescuento() {
        return subtotal().multiply(descuentoPorcentaje).divide(CIEN, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal costoEnvio() {
        return estrategiaEnvio.calcularCosto(datosEnvio());
    }

    public int diasEstimadosEnvio() {
        return estrategiaEnvio.diasEstimados(datosEnvio());
    }

    public BigDecimal total() {
        return subtotal().subtract(montoDescuento()).add(costoEnvio()).setScale(2, RoundingMode.HALF_UP);
    }

    // ---------------------------------------------------------------- internos

    private DatosEnvio datosEnvio() {
        return new DatosEnvio(pesoTotalKg(), subtotal(), destino);
    }

    private void cambiarEstado(EstadoPedido nuevoEstado) {
        NombreEstado anterior = estado.nombre();
        this.estado = nuevoEstado;
        publicador.publicar(new EventoCambioEstado(
                id, clienteId, anterior, nuevoEstado.nombre(), reloj.instant(), items));
    }
}
