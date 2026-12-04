package edu.uniajc.logistics.observador;

import edu.uniajc.logistics.evento.EventoCambioEstado;
import edu.uniajc.logistics.evento.ObservadorPedido;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Simula el envío de un correo o notificación push con el nuevo estado del pedido. */
public class ClienteNotificador implements ObservadorPedido {

    private final List<String> mensajes = new CopyOnWriteArrayList<>();

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        mensajes.add("[EMAIL/PUSH -> %s] Su pedido %s cambió de '%s' a '%s'".formatted(
                evento.clienteId(), evento.pedidoId(),
                evento.estadoAnterior().etiqueta(), evento.estadoNuevo().etiqueta()));
    }

    public List<String> mensajesEnviados() {
        return List.copyOf(mensajes);
    }
}
