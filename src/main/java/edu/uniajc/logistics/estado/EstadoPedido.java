package edu.uniajc.logistics.estado;

import edu.uniajc.logistics.modelo.NombreEstado;

/**
 * Patrón State: cada estado decide qué acciones admite y a qué estado transiciona.
 * Las acciones no admitidas lanzan una excepción de dominio (ver {@link EstadoPedidoBase}).
 */
public interface EstadoPedido {

    NombreEstado nombre();

    void pagar(ContextoPedido contexto);

    void preparar(ContextoPedido contexto);

    void enviar(ContextoPedido contexto);

    void entregar(ContextoPedido contexto);

    void cancelar(ContextoPedido contexto);

    /** Lanza excepción si el cliente ya no puede cambiar la modalidad de envío. */
    void verificarCambioDeEnvio(ContextoPedido contexto);

    /** Lanza excepción si el operador ya no puede modificar el pedido (descuento, dirección, undo). */
    void verificarModificacionAdministrativa(ContextoPedido contexto);
}
