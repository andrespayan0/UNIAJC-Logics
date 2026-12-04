package edu.uniajc.logistics.estado;

import edu.uniajc.logistics.modelo.NombreEstado;

/** El pedido se está alistando en bodega. Puede despacharse o cancelarse. */
public final class EstadoEnPreparacion extends EstadoAntesDeEnvio {

    public static final EstadoEnPreparacion INSTANCE = new EstadoEnPreparacion();

    private EstadoEnPreparacion() {
    }

    @Override
    public NombreEstado nombre() {
        return NombreEstado.EN_PREPARACION;
    }

    @Override
    public void enviar(ContextoPedido contexto) {
        contexto.transicionarA(EstadoEnviado.INSTANCE);
    }
}
