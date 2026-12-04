package edu.uniajc.logistics.modelo;

import java.util.Objects;

/** Dirección de entrega (objeto de valor inmutable). */
public record Direccion(String calle, String ciudad, String pais, ZonaGeografica zona) {

    public Direccion {
        Objects.requireNonNull(calle, "calle");
        Objects.requireNonNull(ciudad, "ciudad");
        Objects.requireNonNull(pais, "pais");
        Objects.requireNonNull(zona, "zona");
    }

    public String resumen() {
        return "%s, %s, %s".formatted(calle, ciudad, pais);
    }
}
