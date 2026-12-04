package edu.uniajc.logistics.validacion;

import edu.uniajc.logistics.pedido.Pedido;
import java.math.BigDecimal;

/** Rechaza pedidos cuyo monto supera un umbral sospechoso cuando el cliente no tiene historial previo. */
public class ValidadorFraude extends ValidadorBase {

    private final HistorialClientes historial;
    private final BigDecimal umbralSospechoso;

    public ValidadorFraude(HistorialClientes historial, BigDecimal umbralSospechoso) {
        this.historial = historial;
        this.umbralSospechoso = umbralSospechoso;
    }

    @Override
    protected ResultadoValidacion evaluar(Pedido pedido) {
        boolean sospechoso = pedido.subtotal().compareTo(umbralSospechoso) > 0
                && !historial.tieneHistorial(pedido.clienteId());
        return ResultadoValidacion.si(!sospechoso, nombre(),
                () -> "Monto %s supera el umbral sospechoso %s y el cliente %s no tiene historial previo"
                        .formatted(pedido.subtotal().toPlainString(), umbralSospechoso.toPlainString(),
                                pedido.clienteId()));
    }
}
