package edu.uniajc.logistics.observador;

import edu.uniajc.logistics.evento.EventoCambioEstado;
import edu.uniajc.logistics.evento.ObservadorPedido;
import edu.uniajc.logistics.modelo.ItemPedido;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Genera la orden de alistamiento. Se suscribe únicamente al estado PAGADO
 * (ver {@code PublicadorEventos#suscribir(NombreEstado, ObservadorPedido)}), por eso no filtra.
 */
public class BodegaListener implements ObservadorPedido {

    public record OrdenAlistamiento(String pedidoId, List<ItemPedido> items, Instant generadaEn) {
    }

    private final List<OrdenAlistamiento> ordenes = new CopyOnWriteArrayList<>();

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        ordenes.add(new OrdenAlistamiento(evento.pedidoId(), evento.items(), evento.marcaDeTiempo()));
    }

    public List<OrdenAlistamiento> ordenes() {
        return List.copyOf(ordenes);
    }
}
