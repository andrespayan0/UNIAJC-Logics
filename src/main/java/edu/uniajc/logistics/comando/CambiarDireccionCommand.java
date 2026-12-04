package edu.uniajc.logistics.comando;

import edu.uniajc.logistics.modelo.Direccion;
import edu.uniajc.logistics.pedido.Pedido;

/** Cambia la dirección de entrega; undo() restituye la dirección anterior. */
public class CambiarDireccionCommand implements PedidoCommand {

    private final Pedido pedido;
    private final Direccion nuevaDireccion;
    private Direccion direccionPrevia;

    public CambiarDireccionCommand(Pedido pedido, Direccion nuevaDireccion) {
        this.pedido = pedido;
        this.nuevaDireccion = nuevaDireccion;
    }

    @Override
    public void execute() {
        Direccion previa = pedido.destino();
        pedido.cambiarDireccion(nuevaDireccion);
        this.direccionPrevia = previa;
    }

    @Override
    public void undo() {
        pedido.cambiarDireccion(direccionPrevia);
    }

    @Override
    public String descripcion() {
        return "Cambiar dirección del pedido %s a %s".formatted(pedido.id(), nuevaDireccion.resumen());
    }
}
