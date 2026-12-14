package com.ejemplo.parking.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de Consola (Problema 1, paso 3): lectura de fechas desde teclado simulado.
 */
class ConsolaTest {

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();

    private Consola consola(String entrada) {
        return new Consola(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(salida, true, StandardCharsets.UTF_8));
    }

    private String textoEscrito() {
        return salida.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("escribir muestra el texto en la salida")
    void escribir() {
        consola("").escribir("Hola");
        assertTrue(textoEscrito().contains("Hola"));
    }

    @Test
    @DisplayName("leerLinea muestra el mensaje y quita los espacios")
    void leerLinea() {
        assertEquals("texto", consola("   texto  \n").leerLinea("Mensaje: "));
        assertTrue(textoEscrito().contains("Mensaje: "));
    }

    @Test
    @DisplayName("leerFechaHora interpreta una fecha con formato dd/MM/yyyy HH:mm")
    void leerFechaValida() {
        assertEquals(LocalDateTime.of(2026, 12, 2, 9, 30),
                consola("02/12/2026 09:30\n").leerFechaHora("Entrada"));
    }

    @Test
    @DisplayName("leerFechaHora vuelve a pedir la fecha si no es válida")
    void leerFechaInvalidaYLuegoValida() {
        LocalDateTime leida = consola("hola\n31/02/2026 10:00\n01/01/2027 00:00\n").leerFechaHora("Entrada");
        assertEquals(LocalDateTime.of(2027, 1, 1, 0, 0), leida);
        assertTrue(textoEscrito().contains("Fecha no válida"));
    }
}
