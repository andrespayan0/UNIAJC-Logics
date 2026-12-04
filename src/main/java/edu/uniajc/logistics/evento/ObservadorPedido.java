package edu.uniajc.logistics.evento;

/** Patrón Observer: contrato que implementa cada suscriptor del motor de pedidos. */
public interface ObservadorPedido {

    void alCambiarEstado(EventoCambioEstado evento);
}
