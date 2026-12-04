package edu.uniajc.logistics.estado;

import edu.uniajc.logistics.modelo.NombreEstado;

/** Pedido creado y a la espera de pago. Único estado donde se puede cambiar la modalidad de envío. */
public final class EstadoPendiente extends EstadoAntesDeEnvio {

    public static final EstadoPendiente INSTANCE = new EstadoPendiente();

    private EstadoPendiente() {
    }

    @Override
    public NombreEstado nombre() {
        return NombreEstado.PENDIENTE;
    }

    @Override
    public void pagar(ContextoPedido contexto) {
        contexto.transicionarA(EstadoPagado.INSTANCE);
    }

    @Override
    public void verificarCambioDeEnvio(ContextoPedido contexto) {
        // Permitido: el pago aún no se ha realizado.
    }
}
