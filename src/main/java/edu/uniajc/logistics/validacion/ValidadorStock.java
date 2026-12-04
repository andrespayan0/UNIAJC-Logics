package edu.uniajc.logistics.validacion;

import edu.uniajc.logistics.pedido.Pedido;

/** Verifica la disponibilidad de todos los productos del pedido. */
public class ValidadorStock extends ValidadorBase {

    private final ServicioInventario inventario;

    public ValidadorStock(ServicioInventario inventario) {
        this.inventario = inventario;
    }

    @Override
    protected ResultadoValidacion evaluar(Pedido pedido) {
        return pedido.items().stream()
                .filter(item -> inventario.stockDisponible(item.sku()) < item.cantidad())
                .findFirst()
                .map(item -> ResultadoValidacion.rechazar(nombre(),
                        "Stock insuficiente para SKU %s: solicitado %d, disponible %d"
                                .formatted(item.sku(), item.cantidad(), inventario.stockDisponible(item.sku()))))
                .orElseGet(ResultadoValidacion::aprobar);
    }
}
