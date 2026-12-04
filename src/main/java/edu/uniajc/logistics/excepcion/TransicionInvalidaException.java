package edu.uniajc.logistics.excepcion;

import edu.uniajc.logistics.modelo.NombreEstado;

/** La acción solicitada no está permitida desde el estado actual del pedido. */
public class TransicionInvalidaException extends ExcepcionDominio {

    private final String pedidoId;
    private final NombreEstado estadoActual;
    private final String accion;

    public TransicionInvalidaException(String pedidoId, NombreEstado estadoActual, String accion) {
        super("Transición inválida: no se puede '%s' el pedido %s en estado %s"
                .formatted(accion, pedidoId, estadoActual));
        this.pedidoId = pedidoId;
        this.estadoActual = estadoActual;
        this.accion = accion;
    }

    public String pedidoId() {
        return pedidoId;
    }

    public NombreEstado estadoActual() {
        return estadoActual;
    }

    public String accion() {
        return accion;
    }
}
