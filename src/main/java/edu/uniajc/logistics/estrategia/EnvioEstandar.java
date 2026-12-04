package edu.uniajc.logistics.estrategia;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Estándar: tarifa base fija + costo por peso. */
public class EnvioEstandar implements EstrategiaEnvio {

    private final BigDecimal tarifaBase;
    private final BigDecimal costoPorKg;

    public EnvioEstandar() {
        this(new BigDecimal("8000"), new BigDecimal("1500"));
    }

    public EnvioEstandar(BigDecimal tarifaBase, BigDecimal costoPorKg) {
        this.tarifaBase = tarifaBase;
        this.costoPorKg = costoPorKg;
    }

    @Override
    public String nombre() {
        return "Envío Estándar";
    }

    @Override
    public BigDecimal calcularCosto(DatosEnvio datos) {
        return tarifaBase.add(datos.pesoTotalKg().multiply(costoPorKg)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public int diasEstimados(DatosEnvio datos) {
        return 5;
    }
}
