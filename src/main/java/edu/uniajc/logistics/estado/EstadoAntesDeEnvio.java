package edu.uniajc.logistics.estado;

/**
 * Comportamiento común de Pendiente, Pagado y EnPreparacion: se puede cancelar
 * y el operador aún puede modificar el pedido (descuentos, dirección, undo).
 */
public abstract class EstadoAntesDeEnvio extends EstadoPedidoBase {

    @Override
    public void cancelar(ContextoPedido contexto) {
        contexto.transicionarA(EstadoCancelado.INSTANCE);
    }

    @Override
    public void verificarModificacionAdministrativa(ContextoPedido contexto) {
        // Permitido: el pedido todavía no ha sido despachado.
    }
}
