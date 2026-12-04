package edu.uniajc.logistics.evento;

import edu.uniajc.logistics.modelo.ItemPedido;
import edu.uniajc.logistics.modelo.NombreEstado;
import java.time.Instant;
import java.util.List;

/** Evento inmutable emitido por cada transición exitosa de estado. */
public record EventoCambioEstado(String pedidoId, String clienteId,
                                 NombreEstado estadoAnterior, NombreEstado estadoNuevo,
                                 Instant marcaDeTiempo, List<ItemPedido> items) {

    public EventoCambioEstado {
        items = List.copyOf(items);
    }
}
