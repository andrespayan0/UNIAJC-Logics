package edu.uniajc.logistics.comando;

/** Patrón Command: operación administrativa reversible sobre un pedido. */
public interface PedidoCommand {

    void execute();

    void undo();

    String descripcion();
}
