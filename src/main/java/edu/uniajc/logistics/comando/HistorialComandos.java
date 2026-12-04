package edu.uniajc.logistics.comando;

import edu.uniajc.logistics.excepcion.OperacionNoPermitidaException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * Invoker del patrón Command: ejecuta comandos, conserva la pila para deshacer y un historial de auditoría.
 * Si el pedido ya fue enviado, el propio Pedido rechaza tanto la ejecución como el undo (State).
 */
public class HistorialComandos {

    private final Deque<PedidoCommand> ejecutados = new ArrayDeque<>();
    private final List<String> auditoria = new ArrayList<>();

    public void ejecutar(PedidoCommand comando) {
        comando.execute();
        ejecutados.push(comando);
        auditoria.add("EJECUTADO: " + comando.descripcion());
    }

    public void deshacerUltimo() {
        PedidoCommand ultimo = Optional.ofNullable(ejecutados.peek())
                .orElseThrow(() -> new OperacionNoPermitidaException("No hay comandos para deshacer"));
        ultimo.undo();
        ejecutados.pop();
        auditoria.add("DESHECHO:   " + ultimo.descripcion());
    }

    public List<String> auditoria() {
        return List.copyOf(auditoria);
    }

    public int comandosDeshacibles() {
        return ejecutados.size();
    }
}
