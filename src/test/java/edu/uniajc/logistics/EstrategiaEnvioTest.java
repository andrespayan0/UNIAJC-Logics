package edu.uniajc.logistics;

import static edu.uniajc.logistics.Escenario.dinero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.uniajc.logistics.estrategia.DatosEnvio;
import edu.uniajc.logistics.estrategia.EnvioEstandar;
import edu.uniajc.logistics.estrategia.EnvioExpress;
import edu.uniajc.logistics.estrategia.EnvioInternacional;
import edu.uniajc.logistics.estrategia.EstrategiaEnvio;
import edu.uniajc.logistics.excepcion.OperacionNoPermitidaException;
import edu.uniajc.logistics.pedido.Pedido;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Patrón Strategy: cálculo dinámico de envío")
class EstrategiaEnvioTest {

    /**
     * Estrategia NUEVA definida solo en esta prueba: demuestra el Principio Abierto/Cerrado.
     * Para soportarla no se modificó ni una sola línea de Pedido ni de las estrategias existentes.
     */
    static class EnvioPorDron implements EstrategiaEnvio {
        @Override
        public String nombre() {
            return "Envío por dron";
        }

        @Override
        public BigDecimal calcularCosto(DatosEnvio datos) {
            return new BigDecimal("30000").setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public int diasEstimados(DatosEnvio datos) {
            return 1;
        }
    }

    @Test
    @DisplayName("Estándar = tarifa base fija + costo por peso (8.000 + 1,2 kg x 1.500)")
    void envioEstandar() {
        Pedido pedido = new Escenario(new EnvioEstandar()).pedido;
        assertEquals(dinero("9800.00"), pedido.costoEnvio());
        assertEquals(dinero("229800.00"), pedido.total());
        assertEquals(5, pedido.diasEstimadosEnvio());
    }

    @Test
    @DisplayName("Express = tarifa base x 1,8 + prioridad de despacho (8.000 x 1,8 + 5.000)")
    void envioExpress() {
        Pedido pedido = new Escenario(new EnvioExpress()).pedido;
        assertEquals(dinero("19400.00"), pedido.costoEnvio());
        assertEquals(dinero("239400.00"), pedido.total());
        assertEquals(1, pedido.diasEstimadosEnvio());
    }

    @Test
    @DisplayName("Internacional = tarifa de la zona + recargo arancelario sobre el subtotal")
    void envioInternacional() {
        Escenario e = new Escenario(new EnvioInternacional());
        e.pedido.cambiarDireccion(Escenario.MIAMI);
        // 60.000 (Norteamérica) + 12 % de 220.000 (26.400) = 86.400
        assertEquals(dinero("86400.00"), e.pedido.costoEnvio());
        assertEquals(dinero("306400.00"), e.pedido.total());
    }

    @Test
    @DisplayName("Cambiar la estrategia en tiempo de ejecución recalcula el total de forma transparente")
    void cambioDinamicoRecalculaTotal() {
        Pedido pedido = new Escenario(new EnvioEstandar()).pedido;
        assertEquals(dinero("229800.00"), pedido.total());

        pedido.cambiarEstrategiaEnvio(new EnvioExpress());
        assertEquals(dinero("239400.00"), pedido.total());

        pedido.cambiarEstrategiaEnvio(new EnvioEstandar());
        assertEquals(dinero("229800.00"), pedido.total());
    }

    @Test
    @DisplayName("El descuento se combina con el envío: 10 % sobre 220.000 + envío estándar")
    void totalConDescuento() {
        Pedido pedido = new Escenario().pedido;
        pedido.aplicarDescuento(BigDecimal.TEN);
        assertEquals(dinero("22000.00"), pedido.montoDescuento());
        assertEquals(dinero("207800.00"), pedido.total());
    }

    @Test
    @DisplayName("No se puede cambiar la modalidad de envío después del pago")
    void noSeCambiaEnvioTrasPagar() {
        Pedido pedido = new Escenario().pedido;
        pedido.pagar();
        assertThrows(OperacionNoPermitidaException.class, () -> pedido.cambiarEstrategiaEnvio(new EnvioExpress()));
        assertEquals(dinero("229800.00"), pedido.total(), "el total no debe alterarse");
    }

    @Test
    @DisplayName("OCP: una estrategia nueva funciona sin modificar clases existentes")
    void principioAbiertoCerrado() {
        Pedido pedido = new Escenario().pedido;
        EstrategiaEnvio dron = new EnvioPorDron();

        pedido.cambiarEstrategiaEnvio(dron);

        assertSame(dron, pedido.estrategiaEnvio());
        assertEquals(dinero("30000.00"), pedido.costoEnvio());
        assertEquals(dinero("250000.00"), pedido.total());
        assertEquals("Envío por dron", pedido.estrategiaEnvio().nombre());
    }
}
