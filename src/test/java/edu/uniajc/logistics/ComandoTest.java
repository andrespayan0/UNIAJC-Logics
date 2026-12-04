package edu.uniajc.logistics;

import static edu.uniajc.logistics.Escenario.dinero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.uniajc.logistics.comando.AplicarDescuentoCommand;
import edu.uniajc.logistics.comando.CambiarDireccionCommand;
import edu.uniajc.logistics.comando.HistorialComandos;
import edu.uniajc.logistics.excepcion.OperacionNoPermitidaException;
import edu.uniajc.logistics.pedido.Pedido;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Patrón Command: operaciones administrativas reversibles")
class ComandoTest {

    @Test
    @DisplayName("AplicarDescuentoCommand modifica el total y undo() lo revierte")
    void descuentoYUndo() {
        Pedido pedido = new Escenario().pedido;
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("10")));
        assertEquals(dinero("207800.00"), pedido.total());

        historial.deshacerUltimo();
        assertEquals(dinero("229800.00"), pedido.total());
        assertEquals(0, pedido.descuentoPorcentaje().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("CambiarDireccionCommand cambia el destino y undo() restituye el anterior")
    void direccionYUndo() {
        Pedido pedido = new Escenario().pedido;
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new CambiarDireccionCommand(pedido, Escenario.BOGOTA));
        assertEquals(Escenario.BOGOTA, pedido.destino());

        historial.deshacerUltimo();
        assertEquals(Escenario.CALI, pedido.destino());
    }

    @Test
    @DisplayName("Undo revierte en orden inverso y restituye el descuento previo, no cero")
    void undoEnOrdenInverso() {
        Pedido pedido = new Escenario().pedido;
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("10")));
        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("25")));
        historial.ejecutar(new CambiarDireccionCommand(pedido, Escenario.BOGOTA));

        historial.deshacerUltimo(); // dirección
        assertEquals(Escenario.CALI, pedido.destino());
        historial.deshacerUltimo(); // 25 % → vuelve al 10 %
        assertEquals(0, pedido.descuentoPorcentaje().compareTo(BigDecimal.TEN));
        historial.deshacerUltimo(); // 10 % → vuelve a 0
        assertEquals(0, pedido.descuentoPorcentaje().compareTo(BigDecimal.ZERO));
        assertEquals(0, historial.comandosDeshacibles());
    }

    @Test
    @DisplayName("Se pueden ejecutar y deshacer comandos mientras el pedido esté Pagado o EnPreparacion")
    void permitidoAntesDelEnvio() {
        Pedido pedido = new Escenario().pedido;
        HistorialComandos historial = new HistorialComandos();
        pedido.pagar();
        pedido.preparar();

        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("5")));
        historial.deshacerUltimo();

        assertEquals(dinero("229800.00"), pedido.total());
    }

    @Test
    @DisplayName("Una vez Enviado, el pedido rechaza nuevos comandos")
    void comandosBloqueadosTrasEnvio() {
        Pedido pedido = new Escenario().pedido;
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        HistorialComandos historial = new HistorialComandos();

        assertThrows(OperacionNoPermitidaException.class,
                () -> historial.ejecutar(new AplicarDescuentoCommand(pedido, BigDecimal.TEN)));
        assertThrows(OperacionNoPermitidaException.class,
                () -> historial.ejecutar(new CambiarDireccionCommand(pedido, Escenario.BOGOTA)));
        assertEquals(0, historial.comandosDeshacibles(), "un comando fallido no queda registrado");
    }

    @Test
    @DisplayName("Una vez Enviado, tampoco se puede deshacer lo hecho antes del despacho")
    void undoBloqueadoTrasEnvio() {
        Pedido pedido = new Escenario().pedido;
        HistorialComandos historial = new HistorialComandos();
        historial.ejecutar(new CambiarDireccionCommand(pedido, Escenario.BOGOTA));
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertThrows(OperacionNoPermitidaException.class, historial::deshacerUltimo);
        assertEquals(Escenario.BOGOTA, pedido.destino(), "la dirección no debe cambiar tras el despacho");
    }

    @Test
    @DisplayName("Deshacer sin comandos previos lanza una excepción de dominio")
    void undoSinComandos() {
        assertThrows(OperacionNoPermitidaException.class, new HistorialComandos()::deshacerUltimo);
    }

    @Test
    @DisplayName("El historial de auditoría registra ejecuciones y reversiones")
    void auditoriaDeComandos() {
        Pedido pedido = new Escenario().pedido;
        HistorialComandos historial = new HistorialComandos();
        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("15")));
        historial.deshacerUltimo();

        List<String> auditoria = historial.auditoria();
        assertEquals(2, auditoria.size());
        assertEquals("EJECUTADO: Aplicar descuento de 15 % al pedido P-1", auditoria.get(0));
        assertEquals("DESHECHO:   Aplicar descuento de 15 % al pedido P-1", auditoria.get(1));
    }

    @Test
    @DisplayName("Un descuento fuera de rango se rechaza y no altera el pedido")
    void descuentoFueraDeRango() {
        Pedido pedido = new Escenario().pedido;
        assertThrows(IllegalArgumentException.class,
                () -> new HistorialComandos().ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("120"))));
        assertEquals(dinero("229800.00"), pedido.total());
    }
}
