package edu.uniajc.logistics.servicio;

import edu.uniajc.logistics.pedido.Pedido;
import edu.uniajc.logistics.validacion.ResultadoValidacion;
import edu.uniajc.logistics.validacion.ValidadorPedido;

/**
 * Punto de entrada de los pedidos: ejecuta la cadena de validación y, si algún eslabón rechaza,
 * cancela el pedido (State) registrando el motivo exacto. La cancelación dispara a los observadores.
 */
public class ServicioPedidos {

    private final ValidadorPedido cadenaValidacion;

    public ServicioPedidos(ValidadorPedido cadenaValidacion) {
        this.cadenaValidacion = cadenaValidacion;
    }

    public ResultadoValidacion recibir(Pedido pedido) {
        ResultadoValidacion resultado = cadenaValidacion.validar(pedido);
        return resultado.resolver(
                () -> resultado,
                rechazo -> {
                    pedido.rechazar(rechazo.descripcion());
                    return resultado;
                });
    }
}
