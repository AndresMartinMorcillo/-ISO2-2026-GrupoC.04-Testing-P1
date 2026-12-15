package com.ejemplo.parking.dominio;

public class EstanciaInvalidaException extends RuntimeException {

    public EstanciaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
