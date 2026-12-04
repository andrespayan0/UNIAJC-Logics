package edu.uniajc.logistics.infraestructura;

import edu.uniajc.logistics.modelo.Direccion;
import edu.uniajc.logistics.validacion.CatalogoRutas;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Red logística simulada: conjunto de destinos (país/ciudad) con cobertura. */
public class CatalogoRutasEnMemoria implements CatalogoRutas {

    private final Set<String> destinosCubiertos = new HashSet<>();

    public CatalogoRutasEnMemoria agregarRuta(String pais, String ciudad) {
        destinosCubiertos.add(clave(pais, ciudad));
        return this;
    }

    @Override
    public boolean existeRuta(Direccion destino) {
        return destinosCubiertos.contains(clave(destino.pais(), destino.ciudad()));
    }

    private static String clave(String pais, String ciudad) {
        return (pais + "/" + ciudad).toLowerCase(Locale.ROOT);
    }
}
