package edu.uniajc.logistics.modelo;

import java.math.BigDecimal;

/** Zonas de envío. La tarifa es un dato de la zona: no se necesita ningún switch para obtenerla. */
public enum ZonaGeografica {
    NACIONAL("0"),
    ANDINA("35000"),
    NORTEAMERICA("60000"),
    EUROPA("95000"),
    ASIA("120000");

    private final BigDecimal tarifa;

    ZonaGeografica(String tarifa) {
        this.tarifa = new BigDecimal(tarifa);
    }

    public BigDecimal tarifa() {
        return tarifa;
    }
}
