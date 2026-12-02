package com.ejemplo.parking.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public class Consola {

    public static final String FORMATO = "dd/MM/yyyy HH:mm";

    private static final DateTimeFormatter FORMATEADOR =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;
    private final PrintStream salida;

    public Consola() {
        this(System.in, System.out);
    }

    public Consola(InputStream entrada, PrintStream salida) {
        this.scanner = new Scanner(entrada);
        this.salida = salida;
    }

    public void escribir(String texto) {
        salida.println(texto);
    }

    public String leerLinea(String mensaje) {
        salida.print(mensaje);
        return scanner.nextLine().trim();
    }

    public LocalDateTime leerFechaHora(String mensaje) {
        while (true) {
            String texto = leerLinea(mensaje + " (" + FORMATO + "): ");
            try {
                return LocalDateTime.parse(texto, FORMATEADOR);
            } catch (DateTimeParseException e) {
                escribir("Fecha no válida. Ejemplo: 02/12/2026 09:30");
            }
        }
    }
}
