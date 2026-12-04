package edu.uniajc.logistics.evento;

import edu.uniajc.logistics.modelo.NombreEstado;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

/**
 * Sujeto del patrón Observer. Admite suscripción global (todos los cambios) o por estado destino,
 * de modo que "reaccionar solo cuando el pedido pasa a PAGADO" se resuelve con un mapa y no con un if.
 */
public class PublicadorEventos {

    private final List<ObservadorPedido> globales = new CopyOnWriteArrayList<>();
    private final Map<NombreEstado, List<ObservadorPedido>> porEstado = new EnumMap<>(NombreEstado.class);

    public void suscribir(ObservadorPedido observador) {
        globales.add(observador);
    }

    public void suscribir(NombreEstado estadoDestino, ObservadorPedido observador) {
        porEstado.computeIfAbsent(estadoDestino, e -> new CopyOnWriteArrayList<>()).add(observador);
    }

    public void cancelarSuscripcion(ObservadorPedido observador) {
        globales.remove(observador);
        porEstado.values().forEach(lista -> lista.remove(observador));
    }

    public void publicar(EventoCambioEstado evento) {
        List<ObservadorPedido> especificos = porEstado.getOrDefault(evento.estadoNuevo(), List.of());
        Stream.concat(globales.stream(), especificos.stream())
                .forEach(observador -> observador.alCambiarEstado(evento));
    }
}
