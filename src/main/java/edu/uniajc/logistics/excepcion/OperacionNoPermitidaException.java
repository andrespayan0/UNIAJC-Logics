package edu.uniajc.logistics.excepcion;

/** Operación administrativa o de configuración no permitida en el estado actual. */
public class OperacionNoPermitidaException extends ExcepcionDominio {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
