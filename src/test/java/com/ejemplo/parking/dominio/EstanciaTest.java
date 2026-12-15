package com.ejemplo.parking.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de Estancia (Problema 1, paso 3): validaciones del constructor
 * (decisiones D1 y D2 del PDF) y cálculo de la duración.
 */
class EstanciaTest {

    private static final LocalDateTime ENTRADA = LocalDateTime.of(2026, 12, 1, 8, 0);

    @Test
    @DisplayName("Una estancia válida guarda la entrada y la salida")
    void estanciaValida() {
        LocalDateTime salida = ENTRADA.plusHours(2);
        Estancia estancia = new Estancia(ENTRADA, salida);
        assertEquals(ENTRADA, estancia.getEntrada());
        assertEquals(salida, estancia.getSalida());
    }

    @Test
    @DisplayName("La duración es la diferencia entre la salida y la entrada")
    void duracion() {
        Estancia estancia = new Estancia(ENTRADA, ENTRADA.plusMinutes(95));
        assertEquals(Duration.ofMinutes(95), estancia.getDuracion());
    }

    @Test
    @DisplayName("VL: entrada igual a salida es válida y dura 0 minutos")
    void entradaIgualSalida() {
        assertEquals(Duration.ZERO, new Estancia(ENTRADA, ENTRADA).getDuracion());
    }

    @Test
    @DisplayName("D1: entrada nula lanza excepción con el mensaje de fechas nulas")
    void entradaNula() {
        EstanciaInvalidaException e = assertThrows(EstanciaInvalidaException.class,
                () -> new Estancia(null, ENTRADA));
        assertEquals("Las fechas de entrada y salida no pueden ser nulas.", e.getMessage());
    }

    @Test
    @DisplayName("D1: salida nula lanza excepción")
    void salidaNula() {
        assertThrows(EstanciaInvalidaException.class, () -> new Estancia(ENTRADA, null));
    }

    @Test
    @DisplayName("D1: entrada y salida nulas lanzan excepción")
    void ambasNulas() {
        assertThrows(EstanciaInvalidaException.class, () -> new Estancia(null, null));
    }

    @Test
    @DisplayName("D2: salida un minuto anterior a la entrada lanza excepción con su mensaje")
    void salidaAnterior() {
        EstanciaInvalidaException e = assertThrows(EstanciaInvalidaException.class,
                () -> new Estancia(ENTRADA, ENTRADA.minusMinutes(1)));
        assertEquals("La fecha de salida no puede ser anterior a la de entrada.", e.getMessage());
    }
}
