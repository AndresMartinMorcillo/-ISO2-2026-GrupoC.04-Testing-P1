package com.ejemplo.parking;

import com.ejemplo.parking.dominio.EstanciaInvalidaException;
import com.ejemplo.parking.dominio.Parking;
import com.ejemplo.parking.ui.Consola;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

public class Main {

    public static void main(String[] args) {
        Consola consola = new Consola();
        try {
            ejecutar(consola, new Parking());
        } catch (NoSuchElementException e) {
            consola.escribir("");
        }
        consola.escribir("Hasta pronto.");
    }

    static void ejecutar(Consola consola, Parking parking) {
        consola.escribir("=== Calculadora de tarifa del aparcamiento ===");
        LocalDateTime entrada = consola.leerFechaHora("Fecha/hora de entrada");
        LocalDateTime salida = consola.leerFechaHora("Fecha/hora de salida");
        mostrarCoste(consola, parking, entrada, salida);
    }

    private static void mostrarCoste(Consola consola, Parking parking, LocalDateTime entrada, LocalDateTime salida) {
        try {
            BigDecimal coste = parking.calcularCoste(entrada, salida);
            consola.escribir("Coste total: " + coste.toPlainString() + " EUR");
        } catch (EstanciaInvalidaException e) {
            consola.escribir("Error: " + e.getMessage());
        }
    }
}
