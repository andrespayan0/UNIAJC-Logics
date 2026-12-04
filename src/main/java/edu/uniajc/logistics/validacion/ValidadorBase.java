package edu.uniajc.logistics.validacion;

import edu.uniajc.logistics.pedido.Pedido;
import java.util.Objects;

/**
 * Plantilla de los eslabones: evalúa su propia regla y, solo si aprueba, delega en el siguiente.
 * Los validadores concretos únicamente implementan {@link #evaluar(Pedido)}.
 */
public abstract class ValidadorBase implements ValidadorPedido {

    private ValidadorPedido siguiente = FinDeCadena.INSTANCE;

    @Override
    public final ResultadoValidacion validar(Pedido pedido) {
        return evaluar(pedido).entonces(() -> siguiente.validar(pedido));
    }

    @Override
    public ValidadorPedido establecerSiguiente(ValidadorPedido siguiente) {
        this.siguiente = Objects.requireNonNull(siguiente, "siguiente");
        return siguiente;
    }

    public String nombre() {
        return getClass().getSimpleName();
    }

    protected abstract ResultadoValidacion evaluar(Pedido pedido);
}
