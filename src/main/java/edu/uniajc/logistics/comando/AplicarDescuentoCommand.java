package edu.uniajc.logistics.comando;

import edu.uniajc.logistics.pedido.Pedido;
import java.math.BigDecimal;

/** Aplica un porcentaje de descuento; undo() restituye el descuento vigente antes de ejecutar. */
public class AplicarDescuentoCommand implements PedidoCommand {

    private final Pedido pedido;
    private final BigDecimal porcentaje;
    private BigDecimal descuentoPrevio;

    public AplicarDescuentoCommand(Pedido pedido, BigDecimal porcentaje) {
        this.pedido = pedido;
        this.porcentaje = porcentaje;
    }

    @Override
    public void execute() {
        BigDecimal previo = pedido.descuentoPorcentaje();
        pedido.aplicarDescuento(porcentaje);
        this.descuentoPrevio = previo;
    }

    @Override
    public void undo() {
        pedido.aplicarDescuento(descuentoPrevio);
    }

    @Override
    public String descripcion() {
        return "Aplicar descuento de %s %% al pedido %s".formatted(porcentaje.toPlainString(), pedido.id());
    }
}
