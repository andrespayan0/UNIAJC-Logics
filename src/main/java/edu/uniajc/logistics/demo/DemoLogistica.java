package edu.uniajc.logistics.demo;

import edu.uniajc.logistics.comando.AplicarDescuentoCommand;
import edu.uniajc.logistics.comando.CambiarDireccionCommand;
import edu.uniajc.logistics.comando.HistorialComandos;
import edu.uniajc.logistics.estrategia.EnvioEstandar;
import edu.uniajc.logistics.estrategia.EnvioExpress;
import edu.uniajc.logistics.evento.PublicadorEventos;
import edu.uniajc.logistics.excepcion.ExcepcionDominio;
import edu.uniajc.logistics.infraestructura.CatalogoRutasEnMemoria;
import edu.uniajc.logistics.infraestructura.HistorialClientesEnMemoria;
import edu.uniajc.logistics.infraestructura.InventarioEnMemoria;
import edu.uniajc.logistics.modelo.Direccion;
import edu.uniajc.logistics.modelo.ItemPedido;
import edu.uniajc.logistics.modelo.NombreEstado;
import edu.uniajc.logistics.modelo.ZonaGeografica;
import edu.uniajc.logistics.observador.AuditoriaLogger;
import edu.uniajc.logistics.observador.BodegaListener;
import edu.uniajc.logistics.observador.ClienteNotificador;
import edu.uniajc.logistics.pedido.Pedido;
import edu.uniajc.logistics.servicio.ServicioPedidos;
import edu.uniajc.logistics.validacion.CadenaValidacion;
import edu.uniajc.logistics.validacion.ResultadoValidacion;
import edu.uniajc.logistics.validacion.ValidadorCobertura;
import edu.uniajc.logistics.validacion.ValidadorFraude;
import edu.uniajc.logistics.validacion.ValidadorStock;
import java.math.BigDecimal;
import java.util.List;

/** Caso de uso completo, de extremo a extremo: validar → pagar → preparar → enviar → entregar. */
public final class DemoLogistica {

    private DemoLogistica() {
    }

    public static void main(String[] args) {
        // --- Infraestructura simulada
        InventarioEnMemoria inventario = new InventarioEnMemoria().agregarStock("MOUSE-01", 10).agregarStock("TECLADO-01", 5);
        HistorialClientesEnMemoria historial = new HistorialClientesEnMemoria().registrarCliente("CLI-1");
        CatalogoRutasEnMemoria rutas = new CatalogoRutasEnMemoria().agregarRuta("Colombia", "Cali").agregarRuta("Colombia", "Bogotá");

        // --- Observer: suscriptores independientes
        PublicadorEventos publicador = new PublicadorEventos();
        ClienteNotificador notificador = new ClienteNotificador();
        BodegaListener bodega = new BodegaListener();
        AuditoriaLogger auditoria = new AuditoriaLogger();
        publicador.suscribir(notificador);
        publicador.suscribir(auditoria);
        publicador.suscribir(NombreEstado.PAGADO, bodega);

        // --- Chain of Responsibility: pipeline configurable
        ServicioPedidos servicio = new ServicioPedidos(CadenaValidacion.de(
                new ValidadorStock(inventario),
                new ValidadorFraude(historial, new BigDecimal("1000000")),
                new ValidadorCobertura(rutas)));

        Direccion cali = new Direccion("Calle 5 # 38-25", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        Direccion bogota = new Direccion("Carrera 7 # 71-21", "Bogotá", "Colombia", ZonaGeografica.NACIONAL);
        List<ItemPedido> items = List.of(
                new ItemPedido("MOUSE-01", "Mouse inalámbrico", 2, new BigDecimal("50000"), new BigDecimal("0.2")),
                new ItemPedido("TECLADO-01", "Teclado mecánico", 1, new BigDecimal("120000"), new BigDecimal("0.8")));

        Pedido pedido = new Pedido("P-1001", "CLI-1", items, cali, new EnvioEstandar(), publicador);

        titulo("1. Chain of Responsibility: validación del pedido");
        ResultadoValidacion resultado = servicio.recibir(pedido);
        System.out.println("Resultado: " + resultado);
        imprimirTotal(pedido);

        titulo("2. Strategy: cambio de modalidad de envío antes del pago");
        pedido.cambiarEstrategiaEnvio(new EnvioExpress());
        imprimirTotal(pedido);

        titulo("3. Command: descuento y cambio de dirección con undo");
        HistorialComandos comandos = new HistorialComandos();
        comandos.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("10")));
        comandos.ejecutar(new CambiarDireccionCommand(pedido, bogota));
        imprimirTotal(pedido);
        comandos.deshacerUltimo();
        System.out.println("Tras undo de la dirección → destino: " + pedido.destino().resumen());

        titulo("4. State + Observer: ciclo de vida");
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        try {
            pedido.cancelar();
        } catch (ExcepcionDominio ex) {
            System.out.println("Cancelación bloqueada → " + ex.getMessage());
        }
        pedido.entregar();
        System.out.println("Estado final: " + pedido.estadoActual());

        titulo("5. Resultados de los suscriptores");
        notificador.mensajesEnviados().forEach(System.out::println);
        System.out.println("--- Órdenes de alistamiento (solo al pasar a Pagado): " + bodega.ordenes().size());
        System.out.println("--- Auditoría");
        auditoria.historial().forEach(System.out::println);
        System.out.println("--- Auditoría de comandos");
        comandos.auditoria().forEach(System.out::println);

        titulo("6. Rechazo en la cadena (stock insuficiente)");
        Pedido enorme = new Pedido("P-1002", "CLI-1",
                List.of(new ItemPedido("MOUSE-01", "Mouse inalámbrico", 99, new BigDecimal("50000"), new BigDecimal("0.2"))),
                cali, new EnvioEstandar(), publicador);
        System.out.println("Resultado: " + servicio.recibir(enorme));
        System.out.println("Estado: " + enorme.estadoActual() + " | motivo: " + enorme.motivoRechazo().orElse("-"));
    }

    private static void imprimirTotal(Pedido p) {
        System.out.printf("Subtotal %s | descuento %s | envío (%s, %d día/s) %s | TOTAL %s%n",
                p.subtotal(), p.montoDescuento(), p.estrategiaEnvio().nombre(),
                p.diasEstimadosEnvio(), p.costoEnvio(), p.total());
    }

    private static void titulo(String texto) {
        System.out.println("\n=== " + texto + " ===");
    }
}
