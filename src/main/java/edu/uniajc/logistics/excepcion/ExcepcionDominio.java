package edu.uniajc.logistics.excepcion;

/** Raíz de las excepciones controladas del dominio de pedidos. */
public class ExcepcionDominio extends RuntimeException {

    public ExcepcionDominio(String mensaje) {
        super(mensaje);
    }
}
