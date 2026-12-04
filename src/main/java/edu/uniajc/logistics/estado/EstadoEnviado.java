package edu.uniajc.logistics.estado;

import edu.uniajc.logistics.modelo.NombreEstado;

/** Pedido despachado: solo puede entregarse. Cancelar lanza CancelacionNoPermitidaException (herencia de la base). */
public final class EstadoEnviado extends EstadoPedidoBase {

    public static final EstadoEnviado INSTANCE = new EstadoEnviado();

    private EstadoEnviado() {
    }

    @Override
    public NombreEstado nombre() {
        return NombreEstado.ENVIADO;
    }

    @Override
    public void entregar(ContextoPedido contexto) {
        contexto.transicionarA(EstadoEntregado.INSTANCE);
    }
}
