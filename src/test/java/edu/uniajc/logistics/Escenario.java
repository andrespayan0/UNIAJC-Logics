package edu.uniajc.logistics;

import edu.uniajc.logistics.estrategia.EnvioEstandar;
import edu.uniajc.logistics.estrategia.EstrategiaEnvio;
import edu.uniajc.logistics.evento.PublicadorEventos;
import edu.uniajc.logistics.modelo.Direccion;
import edu.uniajc.logistics.modelo.ItemPedido;
import edu.uniajc.logistics.modelo.NombreEstado;
import edu.uniajc.logistics.modelo.ZonaGeografica;
import edu.uniajc.logistics.observador.AuditoriaLogger;
import edu.uniajc.logistics.observador.BodegaListener;
import edu.uniajc.logistics.observador.ClienteNotificador;
import edu.uniajc.logistics.pedido.Pedido;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

/** Fixture compartido por las pruebas: un pedido con los tres suscriptores ya conectados. */
public final class Escenario {

    public static final Instant AHORA = Instant.parse("2026-12-03T10:00:00Z");
    public static final Clock RELOJ_FIJO = Clock.fixed(AHORA, ZoneOffset.UTC);

    public static final Direccion CALI =
            new Direccion("Calle 5 # 38-25", "Cali", "Colombia", ZonaGeografica.NACIONAL);
    public static final Direccion BOGOTA =
            new Direccion("Carrera 7 # 71-21", "Bogotá", "Colombia", ZonaGeografica.NACIONAL);
    public static final Direccion MIAMI =
            new Direccion("1 Biscayne Blvd", "Miami", "Estados Unidos", ZonaGeografica.NORTEAMERICA);
    public static final Direccion ATLANTIDA =
            new Direccion("Fondo del mar 1", "Atlántida", "Mar", ZonaGeografica.ASIA);

    public final PublicadorEventos publicador = new PublicadorEventos();
    public final ClienteNotificador notificador = new ClienteNotificador();
    public final AuditoriaLogger auditoria = new AuditoriaLogger();
    public final BodegaListener bodega = new BodegaListener();
    public final Pedido pedido;

    public Escenario() {
        this(new EnvioEstandar());
    }

    public Escenario(EstrategiaEnvio estrategia) {
        publicador.suscribir(notificador);
        publicador.suscribir(auditoria);
        publicador.suscribir(NombreEstado.PAGADO, bodega);
        pedido = nuevoPedido("P-1", "CLI-1", itemsBasicos(), CALI, estrategia, publicador);
    }

    /** 2 mouse (50.000 c/u, 0,2 kg) + 1 teclado (120.000, 0,8 kg) = 220.000 COP y 1,2 kg. */
    public static List<ItemPedido> itemsBasicos() {
        return List.of(
                new ItemPedido("MOUSE-01", "Mouse inalámbrico", 2, new BigDecimal("50000"), new BigDecimal("0.2")),
                new ItemPedido("TECLADO-01", "Teclado mecánico", 1, new BigDecimal("120000"), new BigDecimal("0.8")));
    }

    public static Pedido nuevoPedido(String id, String clienteId, List<ItemPedido> items, Direccion destino,
                                     EstrategiaEnvio estrategia, PublicadorEventos publicador) {
        return new Pedido(id, clienteId, items, destino, estrategia, publicador, RELOJ_FIJO);
    }

    public static BigDecimal dinero(String valor) {
        return new BigDecimal(valor);
    }
}
