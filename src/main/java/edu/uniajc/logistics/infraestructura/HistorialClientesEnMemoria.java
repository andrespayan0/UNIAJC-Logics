package edu.uniajc.logistics.infraestructura;

import edu.uniajc.logistics.validacion.HistorialClientes;
import java.util.HashSet;
import java.util.Set;

/** Historial de clientes simulado para el prototipo. */
public class HistorialClientesEnMemoria implements HistorialClientes {

    private final Set<String> clientesConHistorial = new HashSet<>();

    public HistorialClientesEnMemoria registrarCliente(String clienteId) {
        clientesConHistorial.add(clienteId);
        return this;
    }

    @Override
    public boolean tieneHistorial(String clienteId) {
        return clientesConHistorial.contains(clienteId);
    }
}
