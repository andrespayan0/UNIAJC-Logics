package edu.uniajc.logistics.validacion;

import edu.uniajc.logistics.pedido.Pedido;

/** Comprueba que exista ruta logística hacia el destino del pedido. */
public class ValidadorCobertura extends ValidadorBase {

    private final CatalogoRutas rutas;

    public ValidadorCobertura(CatalogoRutas rutas) {
        this.rutas = rutas;
    }

    @Override
    protected ResultadoValidacion evaluar(Pedido pedido) {
        return ResultadoValidacion.si(rutas.existeRuta(pedido.destino()), nombre(),
                () -> "No existe ruta logística hacia %s".formatted(pedido.destino().resumen()));
    }
}
