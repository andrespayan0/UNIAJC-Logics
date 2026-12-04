package edu.uniajc.logistics.modelo;

import java.math.BigDecimal;
import java.util.Objects;

/** Línea de un pedido (objeto de valor inmutable). */
public record ItemPedido(String sku, String nombre, int cantidad,
                         BigDecimal precioUnitario, BigDecimal pesoUnitarioKg) {

    public ItemPedido {
        Objects.requireNonNull(sku, "sku");
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(precioUnitario, "precioUnitario");
        Objects.requireNonNull(pesoUnitarioKg, "pesoUnitarioKg");
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero: " + cantidad);
        }
    }

    public BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public BigDecimal pesoTotalKg() {
        return pesoUnitarioKg.multiply(BigDecimal.valueOf(cantidad));
    }
}
