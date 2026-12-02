package com.ejemplo.parking.dominio;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Representa el ticket de entrada y el de salida de un aparcamiento.
 * Las comprobaciones se hacen en el constructor, de modo que no puede
 * existir una Estancia inválida. Es inmutable (campos final, sin setters).
 */
public final class Estancia {

    private final LocalDateTime entrada;
    private final LocalDateTime salida;

    public Estancia(LocalDateTime entrada, LocalDateTime salida) {
        if (entrada == null || salida == null) {
            throw new EstanciaInvalidaException("Las fechas de entrada y salida no pueden ser nulas.");
        }
        if (salida.isBefore(entrada)) {
            throw new EstanciaInvalidaException("La fecha de salida no puede ser anterior a la de entrada.");
        }
        this.entrada = entrada;
        this.salida = salida;
    }

    public LocalDateTime getEntrada() {
        return entrada;
    }

    public LocalDateTime getSalida() {
        return salida;
    }

    public Duration getDuracion() {
        return Duration.between(entrada, salida);
    }
}
