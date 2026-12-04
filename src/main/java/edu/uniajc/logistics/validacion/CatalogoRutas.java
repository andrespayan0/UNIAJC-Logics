package edu.uniajc.logistics.validacion;

import edu.uniajc.logistics.modelo.Direccion;

/** Puerto hacia la red logística: indica si existe ruta hacia un destino. */
public interface CatalogoRutas {

    boolean existeRuta(Direccion destino);
}
