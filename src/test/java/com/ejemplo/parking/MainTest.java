package com.ejemplo.parking;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ejemplo.parking.dominio.Parking;
import com.ejemplo.parking.ui.Consola;

/**
 * Pruebas de Main (Problema 1, paso 3): flujo completo con teclado simulado.
 */
class MainTest {

    private final ByteArrayOutputStream salida = new ByteArrayOutputStream();
    private InputStream entradaOriginal;
    private PrintStream salidaOriginal;

    @BeforeEach
    void guardarConsola() {
        entradaOriginal = System.in;
        salidaOriginal = System.out;
    }

    @AfterEach
    void restaurarConsola() {
        System.setIn(entradaOriginal);
        System.setOut(salidaOriginal);
    }

    private Consola consola(String entrada) {
        return new Consola(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(salida, true, StandardCharsets.UTF_8));
    }

    private String textoEscrito() {
        return salida.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("ejecutar muestra el coste de una estancia válida")
    void ejecutarEstanciaValida() {
        Main.ejecutar(consola("01/12/2026 08:00\n01/12/2026 09:00\n"), new Parking());
        assertTrue(textoEscrito().contains("Coste total: 1.50 EUR"));
    }

    @Test
    @DisplayName("ejecutar muestra un error si la salida es anterior a la entrada")
    void ejecutarEstanciaInvalida() {
        Main.ejecutar(consola("02/12/2026 08:00\n01/12/2026 08:00\n"), new Parking());
        assertTrue(textoEscrito().contains("Error: La fecha de salida no puede ser anterior a la de entrada."));
    }

    @Test
    @DisplayName("main termina con despedida aunque se acabe la entrada")
    void mainSinEntrada() {
        System.setIn(new ByteArrayInputStream(new byte[0]));
        System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
        Main.main(new String[0]);
        assertTrue(textoEscrito().contains("Hasta pronto."));
    }

    @Test
    @DisplayName("main calcula el coste con datos introducidos por teclado")
    void mainConEntrada() {
        System.setIn(new ByteArrayInputStream("01/12/2026 08:00\n01/12/2026 08:31\n".getBytes(StandardCharsets.UTF_8)));
        System.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
        Main.main(new String[0]);
        String texto = textoEscrito();
        assertTrue(texto.contains("Coste total: 0.05 EUR"));
        assertTrue(texto.contains("Hasta pronto."));
    }
}
