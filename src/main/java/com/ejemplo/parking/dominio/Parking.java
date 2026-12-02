package com.ejemplo.parking.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Parking {

    static final long MINUTOS_GRATIS = 30;
    static final long MINUTOS_POR_DIA = 24 * 60;
    static final BigDecimal PRECIO_MINUTO = new BigDecimal("0.05");
    static final BigDecimal TOPE_DIARIO = new BigDecimal("20.00");
    static final BigDecimal SIN_COSTE = new BigDecimal("0.00");

    public BigDecimal calcularCoste(LocalDateTime entrada, LocalDateTime salida) {
        return calcularCoste(new Estancia(entrada, salida));
    }

    public BigDecimal calcularCoste(Estancia estancia) {
        long minutosRestantes = estancia.getDuracion().toMinutes();
        BigDecimal total = SIN_COSTE;
        boolean primerDia = true;

        while (minutosRestantes > 0) {
            long minutosDelDia = Math.min(minutosRestantes, MINUTOS_POR_DIA);
            total = total.add(calcularCosteDiario(minutosDelDia, primerDia));
            minutosRestantes -= minutosDelDia;
            primerDia = false;
        }
        return total;
    }

    private BigDecimal calcularCosteDiario(long minutosDelDia, boolean primerDia) {
        long minutosCobrables = calcularMinutosCobrables(minutosDelDia, primerDia);
        return PRECIO_MINUTO.multiply(BigDecimal.valueOf(minutosCobrables)).min(TOPE_DIARIO);
    }

    private long calcularMinutosCobrables(long minutosDelDia, boolean primerDia) {
        return primerDia ? Math.max(0, minutosDelDia - MINUTOS_GRATIS) : minutosDelDia;
    }
}
