package edu.uniajc.logistics.estado;

import edu.uniajc.logistics.excepcion.CancelacionNoPermitidaException;
import edu.uniajc.logistics.excepcion.OperacionNoPermitidaException;
import edu.uniajc.logistics.excepcion.TransicionInvalidaException;

/**
 * Comportamiento por defecto: todo está prohibido. Cada estado concreto sobrescribe únicamente
 * lo que sí permite. Así los estados terminales (Entregado, Cancelado) quedan cerrados sin código extra.
 */
public abstract class EstadoPedidoBase implements EstadoPedido {

    @Override
    public void pagar(ContextoPedido contexto) {
        throw prohibida(contexto, "pagar");
    }

    @Override
    public void preparar(ContextoPedido contexto) {
        throw prohibida(contexto, "preparar");
    }

    @Override
    public void enviar(ContextoPedido contexto) {
        throw prohibida(contexto, "enviar");
    }

    @Override
    public void entregar(ContextoPedido contexto) {
        throw prohibida(contexto, "entregar");
    }

    @Override
    public void cancelar(ContextoPedido contexto) {
        throw new CancelacionNoPermitidaException(contexto.id(), nombre());
    }

    @Override
    public void verificarCambioDeEnvio(ContextoPedido contexto) {
        throw new OperacionNoPermitidaException(
                "El método de envío del pedido %s solo puede cambiarse antes del pago (estado actual: %s)"
                        .formatted(contexto.id(), nombre()));
    }

    @Override
    public void verificarModificacionAdministrativa(ContextoPedido contexto) {
        throw new OperacionNoPermitidaException(
                "El pedido %s ya no admite modificaciones administrativas (estado actual: %s)"
                        .formatted(contexto.id(), nombre()));
    }

    private TransicionInvalidaException prohibida(ContextoPedido contexto, String accion) {
        return new TransicionInvalidaException(contexto.id(), nombre(), accion);
    }

    @Override
    public String toString() {
        return nombre().name();
    }
}
