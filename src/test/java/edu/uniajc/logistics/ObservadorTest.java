package edu.uniajc.logistics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.uniajc.logistics.excepcion.TransicionInvalidaException;
import edu.uniajc.logistics.modelo.NombreEstado;
import edu.uniajc.logistics.observador.AuditoriaLogger.RegistroAuditoria;
import edu.uniajc.logistics.observador.ClienteNotificador;
import edu.uniajc.logistics.pedido.Pedido;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Patrón Observer: notificaciones y auditoría")
class ObservadorTest {

    @Test
    @DisplayName("AuditoriaLogger registra marca de tiempo, estado anterior y estado nuevo")
    void auditoriaRegistraCadaTransicion() {
        Escenario e = new Escenario();
        e.pedido.pagar();
        e.pedido.preparar();
        e.pedido.cancelar();

        List<RegistroAuditoria> historial = e.auditoria.historial();
        assertEquals(List.of(
                new RegistroAuditoria("P-1", NombreEstado.PENDIENTE, NombreEstado.PAGADO, Escenario.AHORA),
                new RegistroAuditoria("P-1", NombreEstado.PAGADO, NombreEstado.EN_PREPARACION, Escenario.AHORA),
                new RegistroAuditoria("P-1", NombreEstado.EN_PREPARACION, NombreEstado.CANCELADO, Escenario.AHORA)),
                historial);
    }

    @Test
    @DisplayName("ClienteNotificador recibe un mensaje por cada cambio de estado")
    void clienteRecibeNotificaciones() {
        Escenario e = new Escenario();
        e.pedido.pagar();
        e.pedido.preparar();

        List<String> mensajes = e.notificador.mensajesEnviados();
        assertEquals(2, mensajes.size());
        assertTrue(mensajes.get(0).contains("'Pendiente' a 'Pagado'"), mensajes.get(0));
        assertTrue(mensajes.get(1).contains("'Pagado' a 'En preparación'"), mensajes.get(1));
    }

    @Test
    @DisplayName("BodegaListener solo se activa cuando el pedido pasa a Pagado")
    void bodegaSoloReaccionaAPagado() {
        Escenario e = new Escenario();
        assertTrue(e.bodega.ordenes().isEmpty());

        e.pedido.pagar();
        assertEquals(1, e.bodega.ordenes().size());
        assertEquals("P-1", e.bodega.ordenes().get(0).pedidoId());
        assertEquals(2, e.bodega.ordenes().get(0).items().size());

        e.pedido.preparar();
        e.pedido.enviar();
        e.pedido.entregar();
        assertEquals(1, e.bodega.ordenes().size(), "los demás cambios de estado no generan órdenes de alistamiento");
        assertEquals(4, e.auditoria.historial().size());
    }

    @Test
    @DisplayName("Un pedido cancelado antes de pagar no genera orden de alistamiento")
    void cancelarSinPagarNoActivaBodega() {
        Escenario e = new Escenario();
        e.pedido.cancelar();
        assertTrue(e.bodega.ordenes().isEmpty());
        assertEquals(1, e.auditoria.historial().size());
    }

    @Test
    @DisplayName("Una transición fallida NO emite eventos")
    void transicionFallidaNoEmiteEventos() {
        Escenario e = new Escenario();
        assertThrows(TransicionInvalidaException.class, e.pedido::preparar);
        assertTrue(e.auditoria.historial().isEmpty());
        assertTrue(e.notificador.mensajesEnviados().isEmpty());
    }

    @Test
    @DisplayName("Un observador desuscrito deja de recibir eventos y los demás siguen igual")
    void cancelarSuscripcion() {
        Escenario e = new Escenario();
        ClienteNotificador extra = new ClienteNotificador();
        e.publicador.suscribir(extra);

        e.pedido.pagar();
        e.publicador.cancelarSuscripcion(extra);
        e.pedido.preparar();

        assertEquals(1, extra.mensajesEnviados().size());
        assertEquals(2, e.notificador.mensajesEnviados().size());
    }

    @Test
    @DisplayName("Varios pedidos comparten el mismo publicador sin mezclar sus eventos")
    void variosPedidosUnPublicador() {
        Escenario e = new Escenario();
        Pedido otro = Escenario.nuevoPedido("P-2", "CLI-2", Escenario.itemsBasicos(),
                Escenario.CALI, e.pedido.estrategiaEnvio(), e.publicador);
        e.pedido.pagar();
        otro.cancelar();

        assertEquals(List.of("P-1", "P-2"),
                e.auditoria.historial().stream().map(RegistroAuditoria::pedidoId).toList());
        assertEquals(1, e.bodega.ordenes().size());
    }
}
