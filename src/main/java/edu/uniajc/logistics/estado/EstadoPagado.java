package edu.uniajc.logistics.estado;

import edu.uniajc.logistics.modelo.NombreEstado;

/** Pago confirmado. Puede pasar a preparación o cancelarse. */
public final class EstadoPagado extends EstadoAntesDeEnvio {

    public static final EstadoPagado INSTANCE = new EstadoPagado();

    private EstadoPagado() {
    }

    @Override
    public NombreEstado nombre() {
        return NombreEstado.PAGADO;
    }

    @Override
    public void preparar(ContextoPedido contexto) {
        contexto.transicionarA(EstadoEnPreparacion.INSTANCE);
    }
}
