package edu.uniajc.logistics.excepcion;

import edu.uniajc.logistics.modelo.NombreEstado;

/** Se intentó cancelar un pedido que ya fue enviado, entregado o cancelado. */
public class CancelacionNoPermitidaException extends TransicionInvalidaException {

    public CancelacionNoPermitidaException(String pedidoId, NombreEstado estadoActual) {
        super(pedidoId, estadoActual, "cancelar");
    }
}
