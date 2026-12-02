package com.ejemplo.parking.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Lógica de negocio del aparcamiento. No depende de la interfaz de usuario.
 *
 * Reglas:
 *  - Los primeros 30 minutos son gratis.
 *  - Después se cobra 0,05 EUR por minuto.
 *  - Tope máximo diario de 20 EUR (cada bloque de 24 h desde la entrada).
 */
public class Parking {

    static final long MINUTOS_GRATIS = 30;
    static final long MINUTOS_POR_DIA = 24 * 60;
    static final BigDecimal PRECIO_MINUTO = new BigDecimal("0.05");
    static final BigDecimal TOPE_DIARIO = new BigDecimal("20.00");

    /**
     * Calcula el coste total de la estancia.
     *
     * @throws EstanciaInvalidaException si alguna fecha es nula o la salida es anterior a la entrada
     */
    public BigDecimal calcularCoste(LocalDateTime entrada, LocalDateTime salida) {
        Estancia estancia = new Estancia(entrada, salida); // valida en el constructor
        return calcularCoste(estancia);
    }

    public BigDecimal calcularCoste(Estancia estancia) {
        long minutosRestantes = estancia.getDuracion().toMinutes();
        BigDecimal total = BigDecimal.ZERO.setScale(2); // siempre dos decimales
        boolean primerDia = true;

        while (minutosRestantes > 0) {
            long minutosDelDia = Math.min(minutosRestantes, MINUTOS_POR_DIA);
            // Los 30 minutos gratuitos solo se descuentan una vez, al principio.
            long minutosCobrables = primerDia ? Math.max(0, minutosDelDia - MINUTOS_GRATIS) : minutosDelDia;

            BigDecimal costeDia = PRECIO_MINUTO.multiply(BigDecimal.valueOf(minutosCobrables));
            total = total.add(costeDia.min(TOPE_DIARIO));

            minutosRestantes -= minutosDelDia;
            primerDia = false;
        }
        return total;
    }
}
