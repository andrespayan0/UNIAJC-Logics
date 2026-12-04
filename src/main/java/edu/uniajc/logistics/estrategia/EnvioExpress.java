package edu.uniajc.logistics.estrategia;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Express: tarifa base x 1,8 + prioridad de despacho. */
public class EnvioExpress implements EstrategiaEnvio {

    private static final BigDecimal FACTOR_EXPRESS = new BigDecimal("1.8");

    private final BigDecimal tarifaBase;
    private final BigDecimal prioridadDespacho;

    public EnvioExpress() {
        this(new BigDecimal("8000"), new BigDecimal("5000"));
    }

    public EnvioExpress(BigDecimal tarifaBase, BigDecimal prioridadDespacho) {
        this.tarifaBase = tarifaBase;
        this.prioridadDespacho = prioridadDespacho;
    }

    @Override
    public String nombre() {
        return "Envío Express";
    }

    @Override
    public BigDecimal calcularCosto(DatosEnvio datos) {
        return tarifaBase.multiply(FACTOR_EXPRESS).add(prioridadDespacho).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public int diasEstimados(DatosEnvio datos) {
        return 1;
    }
}
