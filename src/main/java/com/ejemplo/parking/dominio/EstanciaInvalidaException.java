package com.ejemplo.parking.dominio;

/** Se lanza cuando los datos de una estancia no son válidos. */
public class EstanciaInvalidaException extends RuntimeException {

    public EstanciaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
