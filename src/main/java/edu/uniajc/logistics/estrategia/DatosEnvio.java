package edu.uniajc.logistics.estrategia;

import edu.uniajc.logistics.modelo.Direccion;
import java.math.BigDecimal;

/** Datos del pedido que una estrategia necesita para tarifar. Evita acoplar las estrategias a Pedido. */
public record DatosEnvio(BigDecimal pesoTotalKg, BigDecimal subtotal, Direccion destino) {
}
