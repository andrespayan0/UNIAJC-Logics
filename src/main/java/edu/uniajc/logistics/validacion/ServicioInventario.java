package edu.uniajc.logistics.validacion;

/** Puerto hacia el sistema de inventario. */
public interface ServicioInventario {

    int stockDisponible(String sku);
}
