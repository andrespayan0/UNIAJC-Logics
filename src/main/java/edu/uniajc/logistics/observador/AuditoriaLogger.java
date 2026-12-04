package edu.uniajc.logistics.observador;

import edu.uniajc.logistics.evento.EventoCambioEstado;
import edu.uniajc.logistics.evento.ObservadorPedido;
import edu.uniajc.logistics.modelo.NombreEstado;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Historial de auditoría: marca de tiempo, estado anterior y estado nuevo de cada transición. */
public class AuditoriaLogger implements ObservadorPedido {

    public record RegistroAuditoria(String pedidoId, NombreEstado estadoAnterior,
                                    NombreEstado estadoNuevo, Instant marcaDeTiempo) {
        @Override
        public String toString() {
            return "%s | pedido %s | %s -> %s".formatted(marcaDeTiempo, pedidoId, estadoAnterior, estadoNuevo);
        }
    }

    private final List<RegistroAuditoria> historial = new CopyOnWriteArrayList<>();

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        historial.add(new RegistroAuditoria(evento.pedidoId(), evento.estadoAnterior(),
                evento.estadoNuevo(), evento.marcaDeTiempo()));
    }

    public List<RegistroAuditoria> historial() {
        return List.copyOf(historial);
    }
}
