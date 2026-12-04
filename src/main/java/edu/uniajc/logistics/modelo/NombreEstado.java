package edu.uniajc.logistics.modelo;

/** Identificador de cada estado del ciclo de vida (solo datos, sin comportamiento). */
public enum NombreEstado {
    PENDIENTE("Pendiente"),
    PAGADO("Pagado"),
    EN_PREPARACION("En preparación"),
    ENVIADO("Enviado"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    private final String etiqueta;

    NombreEstado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
