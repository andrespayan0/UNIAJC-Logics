package edu.uniajc.logistics.estrategia;

import java.math.BigDecimal;

/**
 * Patrón Strategy: familia intercambiable de algoritmos de tarifa y tiempo de envío.
 * Agregar una modalidad nueva = crear una clase nueva que implemente esta interfaz (OCP).
 */
public interface EstrategiaEnvio {

    String nombre();

    BigDecimal calcularCosto(DatosEnvio datos);

    int diasEstimados(DatosEnvio datos);
}
