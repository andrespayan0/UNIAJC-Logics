package edu.uniajc.logistics.validacion;

/** Ensambla una cadena configurable: agregar, quitar o reordenar filtros no toca el núcleo del sistema. */
public final class CadenaValidacion {

    private CadenaValidacion() {
    }

    /** Enlaza los validadores en el orden recibido y devuelve la cabeza de la cadena. */
    public static ValidadorPedido de(ValidadorPedido primero, ValidadorPedido... resto) {
        ValidadorPedido actual = primero;
        for (ValidadorPedido siguiente : resto) {
            actual = actual.establecerSiguiente(siguiente);
        }
        return primero;
    }
}
