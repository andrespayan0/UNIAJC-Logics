package edu.uniajc.logistics;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.uniajc.logistics.excepcion.CancelacionNoPermitidaException;
import edu.uniajc.logistics.excepcion.ExcepcionDominio;
import edu.uniajc.logistics.excepcion.TransicionInvalidaException;
import edu.uniajc.logistics.modelo.NombreEstado;
import edu.uniajc.logistics.pedido.Pedido;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("Patrón State: ciclo de vida del pedido")
class EstadoPedidoTest {

    @Test
    @DisplayName("El flujo feliz recorre Pendiente → Pagado → EnPreparacion → Enviado → Entregado")
    void flujoFeliz() {
        Pedido pedido = new Escenario().pedido;
        assertEquals(NombreEstado.PENDIENTE, pedido.estadoActual());
        pedido.pagar();
        assertEquals(NombreEstado.PAGADO, pedido.estadoActual());
        pedido.preparar();
        assertEquals(NombreEstado.EN_PREPARACION, pedido.estadoActual());
        pedido.enviar();
        assertEquals(NombreEstado.ENVIADO, pedido.estadoActual());
        pedido.entregar();
        assertEquals(NombreEstado.ENTREGADO, pedido.estadoActual());
    }

    @Test
    @DisplayName("Un pedido no puede pasar a EnPreparacion si no está Pagado")
    void noSePuedePrepararSinPago() {
        Pedido pedido = new Escenario().pedido;
        TransicionInvalidaException ex = assertThrows(TransicionInvalidaException.class, pedido::preparar);
        assertEquals(NombreEstado.PENDIENTE, ex.estadoActual());
        assertEquals("preparar", ex.accion());
        assertEquals(NombreEstado.PENDIENTE, pedido.estadoActual(), "el estado no debe cambiar tras el fallo");
    }

    @Test
    @DisplayName("No se pueden saltar etapas (enviar o entregar desde Pendiente)")
    void noSePuedenSaltarEtapas() {
        Pedido pedido = new Escenario().pedido;
        assertAll(
                () -> assertThrows(TransicionInvalidaException.class, pedido::enviar),
                () -> assertThrows(TransicionInvalidaException.class, pedido::entregar));
        pedido.pagar();
        assertThrows(TransicionInvalidaException.class, pedido::pagar, "pagar dos veces no es válido");
    }

    static List<Consumer<Pedido>> avancesPrevios() {
        return List.of(
                p -> { },                                      // Pendiente
                Pedido::pagar,                                 // Pagado
                p -> { p.pagar(); p.preparar(); });            // EnPreparacion
    }

    @ParameterizedTest(name = "Cancelar es posible en el escenario #{index}")
    @MethodSource("avancesPrevios")
    @DisplayName("Se puede cancelar en Pendiente, Pagado y EnPreparacion")
    void cancelarAntesDelEnvio(Consumer<Pedido> avance) {
        Pedido pedido = new Escenario().pedido;
        avance.accept(pedido);
        pedido.cancelar();
        assertEquals(NombreEstado.CANCELADO, pedido.estadoActual());
    }

    @Test
    @DisplayName("Cancelar un pedido Enviado lanza una excepción de dominio controlada")
    void cancelarEnviadoLanzaExcepcion() {
        Pedido pedido = new Escenario().pedido;
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        CancelacionNoPermitidaException ex = assertThrows(CancelacionNoPermitidaException.class, pedido::cancelar);
        assertEquals(NombreEstado.ENVIADO, ex.estadoActual());
        assertEquals(NombreEstado.ENVIADO, pedido.estadoActual());
    }

    @Test
    @DisplayName("Entregado es terminal: ninguna acción es posible")
    void entregadoEsTerminal() {
        Pedido pedido = new Escenario().pedido;
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();
        assertAll(
                () -> assertThrows(ExcepcionDominio.class, pedido::pagar),
                () -> assertThrows(ExcepcionDominio.class, pedido::preparar),
                () -> assertThrows(ExcepcionDominio.class, pedido::enviar),
                () -> assertThrows(ExcepcionDominio.class, pedido::entregar),
                () -> assertThrows(ExcepcionDominio.class, pedido::cancelar),
                () -> assertThrows(ExcepcionDominio.class, () -> pedido.aplicarDescuento(BigDecimal.TEN)),
                () -> assertThrows(ExcepcionDominio.class, () -> pedido.cambiarDireccion(Escenario.BOGOTA)));
        assertEquals(NombreEstado.ENTREGADO, pedido.estadoActual());
    }

    @Test
    @DisplayName("Cancelado también es terminal")
    void canceladoEsTerminal() {
        Pedido pedido = new Escenario().pedido;
        pedido.cancelar();
        assertAll(
                () -> assertThrows(ExcepcionDominio.class, pedido::pagar),
                () -> assertThrows(ExcepcionDominio.class, pedido::cancelar),
                () -> assertThrows(ExcepcionDominio.class, pedido::enviar));
    }
}
