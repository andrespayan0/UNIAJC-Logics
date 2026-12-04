package edu.uniajc.logistics.estrategia;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Internacional: tarifa por zona geográfica + recargo arancelario (porcentaje sobre el subtotal). */
public class EnvioInternacional implements EstrategiaEnvio {

    private final BigDecimal recargoArancelario;

    public EnvioInternacional() {
        this(new BigDecimal("0.12"));
    }

    public EnvioInternacional(BigDecimal recargoArancelario) {
        this.recargoArancelario = recargoArancelario;
    }

    @Override
    public String nombre() {
        return "Envío Internacional";
    }

    @Override
    public BigDecimal calcularCosto(DatosEnvio datos) {
        BigDecimal tarifaZona = datos.destino().zona().tarifa();
        BigDecimal arancel = datos.subtotal().multiply(recargoArancelario);
        return tarifaZona.add(arancel).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public int diasEstimados(DatosEnvio datos) {
        return 12;
    }
}
