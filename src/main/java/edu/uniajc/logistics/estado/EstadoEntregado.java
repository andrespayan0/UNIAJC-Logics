package edu.uniajc.logistics.estado;

import edu.uniajc.logistics.modelo.NombreEstado;

/** Estado terminal: no sobrescribe nada, por lo que toda acción lanza una excepción de dominio. */
public final class EstadoEntregado extends EstadoPedidoBase {

    public static final EstadoEntregado INSTANCE = new EstadoEntregado();

    private EstadoEntregado() {
    }

    @Override
    public NombreEstado nombre() {
        return NombreEstado.ENTREGADO;
    }
}
