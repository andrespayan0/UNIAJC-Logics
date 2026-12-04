package edu.uniajc.logistics.estado;

import edu.uniajc.logistics.modelo.NombreEstado;

/** Estado terminal: el pedido cancelado no admite ninguna acción posterior. */
public final class EstadoCancelado extends EstadoPedidoBase {

    public static final EstadoCancelado INSTANCE = new EstadoCancelado();

    private EstadoCancelado() {
    }

    @Override
    public NombreEstado nombre() {
        return NombreEstado.CANCELADO;
    }
}
