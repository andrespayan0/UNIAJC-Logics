package edu.uniajc.logistics.infraestructura;

import edu.uniajc.logistics.validacion.ServicioInventario;
import java.util.HashMap;
import java.util.Map;

/** Inventario simulado para el prototipo. */
public class InventarioEnMemoria implements ServicioInventario {

    private final Map<String, Integer> stock = new HashMap<>();

    public InventarioEnMemoria agregarStock(String sku, int unidades) {
        stock.merge(sku, unidades, Integer::sum);
        return this;
    }

    @Override
    public int stockDisponible(String sku) {
        return stock.getOrDefault(sku, 0);
    }
}
