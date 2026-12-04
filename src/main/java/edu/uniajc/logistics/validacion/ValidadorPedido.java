package edu.uniajc.logistics.validacion;

import edu.uniajc.logistics.pedido.Pedido;

/** Patrón Chain of Responsibility: manejador (Handler) de la cadena de validación. */
public interface ValidadorPedido {

    ResultadoValidacion validar(Pedido pedido);

    /** Enlaza el siguiente eslabón y lo devuelve, para poder escribir {@code a.establecerSiguiente(b).establecerSiguiente(c)}. */
    ValidadorPedido establecerSiguiente(ValidadorPedido siguiente);
}
