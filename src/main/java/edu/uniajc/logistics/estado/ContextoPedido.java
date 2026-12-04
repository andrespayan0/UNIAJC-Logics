package edu.uniajc.logistics.estado;

/**
 * Vista mínima del pedido que los estados pueden usar. Al depender de esta interfaz (y no de Pedido)
 * el paquete {@code estado} no conoce al paquete {@code pedido}: no hay dependencia circular.
 */
public interface ContextoPedido {

    String id();

    void transicionarA(EstadoPedido nuevoEstado);
}
