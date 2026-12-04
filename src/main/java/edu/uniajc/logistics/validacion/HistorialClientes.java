package edu.uniajc.logistics.validacion;

/** Puerto hacia el historial de compras de clientes. */
public interface HistorialClientes {

    boolean tieneHistorial(String clienteId);
}
