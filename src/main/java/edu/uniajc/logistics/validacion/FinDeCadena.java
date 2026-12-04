package edu.uniajc.logistics.validacion;

import edu.uniajc.logistics.pedido.Pedido;

/** Objeto Nulo: cierra la cadena aprobando el pedido, así ningún eslabón pregunta si "hay siguiente". */
final class FinDeCadena implements ValidadorPedido {

    static final FinDeCadena INSTANCE = new FinDeCadena();

    private FinDeCadena() {
    }

    @Override
    public ResultadoValidacion validar(Pedido pedido) {
        return ResultadoValidacion.aprobar();
    }

    @Override
    public ValidadorPedido establecerSiguiente(ValidadorPedido siguiente) {
        return this;
    }
}
