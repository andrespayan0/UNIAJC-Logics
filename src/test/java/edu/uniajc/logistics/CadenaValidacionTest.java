package edu.uniajc.logistics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.uniajc.logistics.infraestructura.CatalogoRutasEnMemoria;
import edu.uniajc.logistics.infraestructura.HistorialClientesEnMemoria;
import edu.uniajc.logistics.infraestructura.InventarioEnMemoria;
import edu.uniajc.logistics.estrategia.EnvioEstandar;
import edu.uniajc.logistics.modelo.Direccion;
import edu.uniajc.logistics.modelo.ItemPedido;
import edu.uniajc.logistics.modelo.NombreEstado;
import edu.uniajc.logistics.pedido.Pedido;
import edu.uniajc.logistics.servicio.ServicioPedidos;
import edu.uniajc.logistics.validacion.CadenaValidacion;
import edu.uniajc.logistics.validacion.ResultadoValidacion;
import edu.uniajc.logistics.validacion.ResultadoValidacion.Rechazado;
import edu.uniajc.logistics.validacion.ValidadorBase;
import edu.uniajc.logistics.validacion.ValidadorCobertura;
import edu.uniajc.logistics.validacion.ValidadorFraude;
import edu.uniajc.logistics.validacion.ValidadorPedido;
import edu.uniajc.logistics.validacion.ValidadorStock;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Patrón Chain of Responsibility: pipeline de validación")
class CadenaValidacionTest {

    private static final BigDecimal UMBRAL = new BigDecimal("1000000");

    private final InventarioEnMemoria inventario = new InventarioEnMemoria()
            .agregarStock("MOUSE-01", 10)
            .agregarStock("TECLADO-01", 5)
            .agregarStock("TV-01", 100);
    private final HistorialClientesEnMemoria historial = new HistorialClientesEnMemoria().registrarCliente("CLI-VIP");
    private final CatalogoRutasEnMemoria rutas = new CatalogoRutasEnMemoria()
            .agregarRuta("Colombia", "Cali")
            .agregarRuta("Colombia", "Bogotá");

    /** Eslabón espía para comprobar si la cadena llegó hasta él. */
    static class Espia extends ValidadorBase {
        int invocaciones;

        @Override
        protected ResultadoValidacion evaluar(Pedido pedido) {
            invocaciones++;
            return ResultadoValidacion.aprobar();
        }
    }

    private ValidadorPedido cadenaCompleta(Espia espia) {
        return CadenaValidacion.de(new ValidadorStock(inventario),
                new ValidadorFraude(historial, UMBRAL),
                new ValidadorCobertura(rutas),
                espia);
    }

    private Pedido pedido(String clienteId, List<ItemPedido> items, Direccion destino) {
        return Escenario.nuevoPedido("P-X", clienteId, items, destino, new EnvioEstandar(), new Escenario().publicador);
    }

    private static ItemPedido item(String sku, int cantidad, String precio) {
        return new ItemPedido(sku, sku, cantidad, new BigDecimal(precio), new BigDecimal("1"));
    }

    @Test
    @DisplayName("Un pedido válido atraviesa toda la cadena y es aprobado")
    void pedidoValidoEsAprobado() {
        Espia espia = new Espia();
        ResultadoValidacion r = cadenaCompleta(espia)
                .validar(pedido("CLI-1", Escenario.itemsBasicos(), Escenario.CALI));
        assertTrue(r.esAprobado());
        assertEquals(1, espia.invocaciones, "el último eslabón debe haberse ejecutado");
    }

    @Test
    @DisplayName("Stock insuficiente: rechaza con el motivo exacto y la cadena se detiene")
    void rechazoPorStock() {
        Espia espia = new Espia();
        Pedido p = pedido("CLI-1", List.of(item("MOUSE-01", 50, "50000")), Escenario.CALI);

        Rechazado rechazo = assertInstanceOf(Rechazado.class, cadenaCompleta(espia).validar(p));

        assertEquals("ValidadorStock", rechazo.validador());
        assertEquals("Stock insuficiente para SKU MOUSE-01: solicitado 50, disponible 10", rechazo.motivo());
        assertEquals(0, espia.invocaciones, "los eslabones posteriores no deben ejecutarse");
    }

    @Test
    @DisplayName("Fraude: monto sobre el umbral sin historial es rechazado; con historial se aprueba")
    void rechazoPorFraude() {
        List<ItemPedido> compraGrande = List.of(item("TV-01", 3, "1500000")); // 4.500.000
        Espia espia = new Espia();

        Rechazado rechazo = assertInstanceOf(Rechazado.class,
                cadenaCompleta(espia).validar(pedido("CLI-NUEVO", compraGrande, Escenario.CALI)));
        assertEquals("ValidadorFraude", rechazo.validador());
        assertEquals("Monto 4500000 supera el umbral sospechoso 1000000 y el cliente CLI-NUEVO no tiene historial previo",
                rechazo.motivo());
        assertEquals(0, espia.invocaciones);

        assertTrue(cadenaCompleta(new Espia())
                .validar(pedido("CLI-VIP", compraGrande, Escenario.CALI)).esAprobado());
    }

    @Test
    @DisplayName("Fraude: un monto bajo no se rechaza aunque el cliente sea nuevo")
    void montoBajoSinHistorialEsAprobado() {
        assertTrue(cadenaCompleta(new Espia())
                .validar(pedido("CLI-NUEVO", Escenario.itemsBasicos(), Escenario.CALI)).esAprobado());
    }

    @Test
    @DisplayName("Cobertura: sin ruta hacia el destino el pedido es rechazado")
    void rechazoPorCobertura() {
        Rechazado rechazo = assertInstanceOf(Rechazado.class, cadenaCompleta(new Espia())
                .validar(pedido("CLI-1", Escenario.itemsBasicos(), Escenario.ATLANTIDA)));
        assertEquals("ValidadorCobertura", rechazo.validador());
        assertEquals("No existe ruta logística hacia Fondo del mar 1, Atlántida, Mar", rechazo.motivo());
    }

    @Test
    @DisplayName("La cadena es configurable: reordenar los validadores cambia el motivo del rechazo")
    void cadenaReordenable() {
        // Pedido que incumple DOS reglas: stock insuficiente y destino sin cobertura
        Pedido p = pedido("CLI-1", List.of(item("MOUSE-01", 50, "50000")), Escenario.ATLANTIDA);

        ValidadorPedido stockPrimero = CadenaValidacion.de(
                new ValidadorStock(inventario), new ValidadorCobertura(rutas));
        ValidadorPedido coberturaPrimero = CadenaValidacion.de(
                new ValidadorCobertura(rutas), new ValidadorStock(inventario));

        assertEquals("ValidadorStock", assertInstanceOf(Rechazado.class, stockPrimero.validar(p)).validador());
        assertEquals("ValidadorCobertura", assertInstanceOf(Rechazado.class, coberturaPrimero.validar(p)).validador());
    }

    @Test
    @DisplayName("Se puede quitar un eslabón sin tocar el resto del sistema")
    void cadenaSinFraude() {
        ValidadorPedido sinFraude = CadenaValidacion.de(new ValidadorStock(inventario), new ValidadorCobertura(rutas));
        List<ItemPedido> compraGrande = List.of(item("TV-01", 3, "1500000"));
        assertTrue(sinFraude.validar(pedido("CLI-NUEVO", compraGrande, Escenario.CALI)).esAprobado());
    }

    @Test
    @DisplayName("ServicioPedidos cancela el pedido rechazado, guarda el motivo y notifica a los observadores")
    void servicioCancelaPedidoRechazado() {
        Escenario e = new Escenario();
        Pedido p = Escenario.nuevoPedido("P-9", "CLI-1", List.of(item("MOUSE-01", 50, "50000")),
                Escenario.CALI, new EnvioEstandar(), e.publicador);
        ServicioPedidos servicio = new ServicioPedidos(cadenaCompleta(new Espia()));

        ResultadoValidacion r = servicio.recibir(p);

        assertInstanceOf(Rechazado.class, r);
        assertEquals(NombreEstado.CANCELADO, p.estadoActual());
        assertEquals("[ValidadorStock] Stock insuficiente para SKU MOUSE-01: solicitado 50, disponible 10",
                p.motivoRechazo().orElseThrow());
        assertEquals(1, e.auditoria.historial().size());
        assertEquals(NombreEstado.CANCELADO, e.auditoria.historial().get(0).estadoNuevo());
        assertTrue(e.bodega.ordenes().isEmpty());
    }

    @Test
    @DisplayName("ServicioPedidos deja el pedido Pendiente cuando la cadena lo aprueba")
    void servicioAceptaPedidoValido() {
        Escenario e = new Escenario();
        ServicioPedidos servicio = new ServicioPedidos(cadenaCompleta(new Espia()));

        assertTrue(servicio.recibir(e.pedido).esAprobado());
        assertEquals(NombreEstado.PENDIENTE, e.pedido.estadoActual());
        assertTrue(e.pedido.motivoRechazo().isEmpty());
    }
}
