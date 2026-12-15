package com.ejemplo.parking.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas de Parking (Problema 1, paso 3).
 *
 * Implementa los casos diseñados en el paso 2
 * (docs/ISO2-2026-GrupoC.04-Testing-P1.pdf):
 *   - Apartado 4: valores límite, clases de equivalencia y conjetura de errores.
 *   - Apartado 6: Each use (EU01-EU16).
 *   - Apartado 7 y Anexo I: Pairwise (PW001-PW096).
 *   - Apartado 8: cobertura de decisiones (DC01-DC06).
 *   - Apartado 9: cobertura MC/DC (MC01-MC03).
 *
 * En las tablas, "EXC" significa que se espera EstanciaInvalidaException.
 */
class ParkingTest {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String EXCEPCION = "EXC";

    private Parking parking;

    @BeforeEach
    void setUp() {
        parking = new Parking();
    }

    // ================= AUXILIARES =================

    private static LocalDateTime fecha(String texto) {
        return LocalDateTime.parse(texto, FORMATO);
    }

    /**
     * Ejecuta un caso de las tablas del PDF: la entrada es fecha + hora, la salida es
     * entrada + minutos y el estado de las referencias sustituye las fechas por null.
     */
    private void comprobarCaso(String fecha, String hora, long minutos, String referencias, String esperado) {
        LocalDateTime entrada = fecha(fecha + " " + hora);
        LocalDateTime salida = entrada.plusMinutes(minutos);
        switch (referencias) {
            case "NORMAL" -> { }
            case "ENTRADA_NULA" -> entrada = null;
            case "SALIDA_NULA" -> salida = null;
            case "AMBAS_NULAS" -> {
                entrada = null;
                salida = null;
            }
            default -> throw new IllegalArgumentException("Estado de referencias desconocido: " + referencias);
        }
        LocalDateTime e = entrada;
        LocalDateTime s = salida;
        if (EXCEPCION.equals(esperado)) {
            assertThrows(EstanciaInvalidaException.class, () -> parking.calcularCoste(e, s));
        } else {
            assertEquals(new BigDecimal(esperado), parking.calcularCoste(e, s));
        }
    }

    private BigDecimal costePorMinutos(long minutos) {
        LocalDateTime entrada = fecha("01/12/2026 08:00");
        return parking.calcularCoste(entrada, entrada.plusMinutes(minutos));
    }

    // ================= APARTADO 4: VALORES LÍMITE Y CLASES DE EQUIVALENCIA =================

    @ParameterizedTest(name = "{0} min -> {1} EUR")
    @DisplayName("VL: coste según la duración (gratuidad, tope y cambio de bloque diario)")
    @CsvSource({
        "0, 0.00",
        "1, 0.00",
        "29, 0.00",
        "30, 0.00",
        "31, 0.05",
        "59, 1.45",
        "60, 1.50",
        "429, 19.95",
        "430, 20.00",
        "431, 20.00",
        "1439, 20.00",
        "1440, 20.00",
        "1441, 20.05",
        "1500, 23.00",
        "2880, 40.00"
    })
    void costeSegunDuracion(long minutos, String esperado) {
        assertEquals(new BigDecimal(esperado), costePorMinutos(minutos));
    }

    @Test
    @DisplayName("CJ: una duración de -1 minuto (salida anterior) lanza excepción")
    void duracionNegativaLanzaExcepcion() {
        LocalDateTime entrada = fecha("01/12/2026 08:00");
        LocalDateTime salida = entrada.minusMinutes(1);
        assertThrows(EstanciaInvalidaException.class, () -> parking.calcularCoste(entrada, salida));
    }

    @Test
    @DisplayName("VL: el cambio de año no altera el cálculo (31/12 23:30 -> 01/01 00:01)")
    void cambioDeAno() {
        assertEquals(new BigDecimal("0.05"),
                parking.calcularCoste(fecha("31/12/2026 23:30"), fecha("01/01/2027 00:01")));
    }

    @ParameterizedTest(name = "{0} min y {1} s -> {2} EUR")
    @DisplayName("Caso adicional: los segundos se truncan (solo se cobran minutos completos)")
    @CsvSource({
        "30, 59, 0.00",
        "31, 59, 0.05"
    })
    void segundosTruncados(long minutos, long segundos, String esperado) {
        LocalDateTime entrada = fecha("01/12/2026 08:00");
        LocalDateTime salida = entrada.plusMinutes(minutos).plusSeconds(segundos);
        assertEquals(new BigDecimal(esperado), parking.calcularCoste(entrada, salida));
    }

    @Test
    @DisplayName("La sobrecarga calcularCoste(Estancia) da el mismo resultado que la de dos fechas")
    void sobrecargaConEstancia() {
        Estancia estancia = new Estancia(fecha("01/12/2026 08:00"), fecha("02/12/2026 09:00"));
        assertEquals(new BigDecimal("23.00"), parking.calcularCoste(estancia));
    }

    @Test
    @DisplayName("La sobrecarga calcularCoste(Estancia) no protege contra null (comportamiento documentado en el PDF)")
    void sobrecargaConEstanciaNula() {
        assertThrows(NullPointerException.class, () -> parking.calcularCoste((Estancia) null));
    }

    // ================= APARTADO 6: EACH USE =================

    @ParameterizedTest(name = "{0}: {1} {2}, {3} min, {4} -> {5}")
    @DisplayName("Each use (EU01-EU16)")
    @CsvSource({
        "EU01, 01/12/2026, 00:00, -1, NORMAL, EXC",
        "EU02, 02/12/2026, 08:00, 0, ENTRADA_NULA, EXC",
        "EU03, 31/12/2026, 12:00, 1, SALIDA_NULA, EXC",
        "EU04, 01/01/2027, 18:00, 29, AMBAS_NULAS, EXC",
        "EU05, 01/12/2026, 23:30, 30, NORMAL, 0.00",
        "EU06, 02/12/2026, 23:59, 31, ENTRADA_NULA, EXC",
        "EU07, 31/12/2026, 00:00, 59, SALIDA_NULA, EXC",
        "EU08, 01/01/2027, 08:00, 60, AMBAS_NULAS, EXC",
        "EU09, 01/12/2026, 12:00, 429, NORMAL, 19.95",
        "EU10, 02/12/2026, 18:00, 430, ENTRADA_NULA, EXC",
        "EU11, 31/12/2026, 23:30, 431, SALIDA_NULA, EXC",
        "EU12, 01/01/2027, 23:59, 1439, AMBAS_NULAS, EXC",
        "EU13, 01/12/2026, 00:00, 1440, NORMAL, 20.00",
        "EU14, 02/12/2026, 08:00, 1441, ENTRADA_NULA, EXC",
        "EU15, 31/12/2026, 12:00, 1500, SALIDA_NULA, EXC",
        "EU16, 01/01/2027, 18:00, 2880, AMBAS_NULAS, EXC"
    })
    void eachUse(String caso, String fecha, String hora, long minutos, String referencias, String esperado) {
        comprobarCaso(fecha, hora, minutos, referencias, esperado);
    }

    // ================= APARTADO 7 Y ANEXO I: PAIRWISE =================

    @ParameterizedTest(name = "{0}: {1} {2}, {3} min, {4} -> {5}")
    @DisplayName("Pairwise (PW001-PW096)")
    @CsvSource({
        "PW001, 01/12/2026, 00:00, -1, NORMAL, EXC",
        "PW002, 02/12/2026, 08:00, -1, AMBAS_NULAS, EXC",
        "PW003, 31/12/2026, 12:00, -1, SALIDA_NULA, EXC",
        "PW004, 01/01/2027, 18:00, -1, ENTRADA_NULA, EXC",
        "PW005, 01/12/2026, 23:30, -1, NORMAL, EXC",
        "PW006, 02/12/2026, 23:59, -1, AMBAS_NULAS, EXC",
        "PW007, 02/12/2026, 00:00, 0, ENTRADA_NULA, EXC",
        "PW008, 31/12/2026, 08:00, 0, NORMAL, 0.00",
        "PW009, 01/01/2027, 12:00, 0, AMBAS_NULAS, EXC",
        "PW010, 01/12/2026, 18:00, 0, SALIDA_NULA, EXC",
        "PW011, 02/12/2026, 23:30, 0, ENTRADA_NULA, EXC",
        "PW012, 31/12/2026, 23:59, 0, NORMAL, 0.00",
        "PW013, 31/12/2026, 00:00, 1, SALIDA_NULA, EXC",
        "PW014, 01/01/2027, 08:00, 1, ENTRADA_NULA, EXC",
        "PW015, 01/12/2026, 12:00, 1, NORMAL, 0.00",
        "PW016, 02/12/2026, 18:00, 1, AMBAS_NULAS, EXC",
        "PW017, 31/12/2026, 23:30, 1, SALIDA_NULA, EXC",
        "PW018, 01/01/2027, 23:59, 1, ENTRADA_NULA, EXC",
        "PW019, 01/01/2027, 00:00, 29, AMBAS_NULAS, EXC",
        "PW020, 01/12/2026, 08:00, 29, SALIDA_NULA, EXC",
        "PW021, 02/12/2026, 12:00, 29, ENTRADA_NULA, EXC",
        "PW022, 31/12/2026, 18:00, 29, NORMAL, 0.00",
        "PW023, 01/01/2027, 23:30, 29, AMBAS_NULAS, EXC",
        "PW024, 01/12/2026, 23:59, 29, SALIDA_NULA, EXC",
        "PW025, 01/12/2026, 00:00, 30, ENTRADA_NULA, EXC",
        "PW026, 02/12/2026, 08:00, 30, NORMAL, 0.00",
        "PW027, 31/12/2026, 12:00, 30, AMBAS_NULAS, EXC",
        "PW028, 01/01/2027, 18:00, 30, SALIDA_NULA, EXC",
        "PW029, 01/12/2026, 23:30, 30, ENTRADA_NULA, EXC",
        "PW030, 02/12/2026, 23:59, 30, NORMAL, 0.00",
        "PW031, 02/12/2026, 00:00, 31, SALIDA_NULA, EXC",
        "PW032, 31/12/2026, 08:00, 31, ENTRADA_NULA, EXC",
        "PW033, 01/01/2027, 12:00, 31, NORMAL, 0.05",
        "PW034, 01/12/2026, 18:00, 31, AMBAS_NULAS, EXC",
        "PW035, 02/12/2026, 23:30, 31, SALIDA_NULA, EXC",
        "PW036, 31/12/2026, 23:59, 31, ENTRADA_NULA, EXC",
        "PW037, 31/12/2026, 00:00, 59, AMBAS_NULAS, EXC",
        "PW038, 01/01/2027, 08:00, 59, SALIDA_NULA, EXC",
        "PW039, 01/12/2026, 12:00, 59, ENTRADA_NULA, EXC",
        "PW040, 02/12/2026, 18:00, 59, NORMAL, 1.45",
        "PW041, 31/12/2026, 23:30, 59, AMBAS_NULAS, EXC",
        "PW042, 01/01/2027, 23:59, 59, SALIDA_NULA, EXC",
        "PW043, 01/01/2027, 00:00, 60, NORMAL, 1.50",
        "PW044, 01/12/2026, 08:00, 60, AMBAS_NULAS, EXC",
        "PW045, 02/12/2026, 12:00, 60, SALIDA_NULA, EXC",
        "PW046, 31/12/2026, 18:00, 60, ENTRADA_NULA, EXC",
        "PW047, 01/01/2027, 23:30, 60, NORMAL, 1.50",
        "PW048, 01/12/2026, 23:59, 60, AMBAS_NULAS, EXC",
        "PW049, 01/12/2026, 00:00, 429, SALIDA_NULA, EXC",
        "PW050, 02/12/2026, 08:00, 429, ENTRADA_NULA, EXC",
        "PW051, 31/12/2026, 12:00, 429, NORMAL, 19.95",
        "PW052, 01/01/2027, 18:00, 429, AMBAS_NULAS, EXC",
        "PW053, 01/12/2026, 23:30, 429, SALIDA_NULA, EXC",
        "PW054, 02/12/2026, 23:59, 429, ENTRADA_NULA, EXC",
        "PW055, 02/12/2026, 00:00, 430, AMBAS_NULAS, EXC",
        "PW056, 31/12/2026, 08:00, 430, SALIDA_NULA, EXC",
        "PW057, 01/01/2027, 12:00, 430, ENTRADA_NULA, EXC",
        "PW058, 01/12/2026, 18:00, 430, NORMAL, 20.00",
        "PW059, 02/12/2026, 23:30, 430, AMBAS_NULAS, EXC",
        "PW060, 31/12/2026, 23:59, 430, SALIDA_NULA, EXC",
        "PW061, 31/12/2026, 00:00, 431, NORMAL, 20.00",
        "PW062, 01/01/2027, 08:00, 431, AMBAS_NULAS, EXC",
        "PW063, 01/12/2026, 12:00, 431, SALIDA_NULA, EXC",
        "PW064, 02/12/2026, 18:00, 431, ENTRADA_NULA, EXC",
        "PW065, 31/12/2026, 23:30, 431, NORMAL, 20.00",
        "PW066, 01/01/2027, 23:59, 431, AMBAS_NULAS, EXC",
        "PW067, 01/01/2027, 00:00, 1439, ENTRADA_NULA, EXC",
        "PW068, 01/12/2026, 08:00, 1439, NORMAL, 20.00",
        "PW069, 02/12/2026, 12:00, 1439, AMBAS_NULAS, EXC",
        "PW070, 31/12/2026, 18:00, 1439, SALIDA_NULA, EXC",
        "PW071, 01/01/2027, 23:30, 1439, ENTRADA_NULA, EXC",
        "PW072, 01/12/2026, 23:59, 1439, NORMAL, 20.00",
        "PW073, 01/12/2026, 00:00, 1440, AMBAS_NULAS, EXC",
        "PW074, 02/12/2026, 08:00, 1440, SALIDA_NULA, EXC",
        "PW075, 31/12/2026, 12:00, 1440, ENTRADA_NULA, EXC",
        "PW076, 01/01/2027, 18:00, 1440, NORMAL, 20.00",
        "PW077, 01/12/2026, 23:30, 1440, AMBAS_NULAS, EXC",
        "PW078, 02/12/2026, 23:59, 1440, SALIDA_NULA, EXC",
        "PW079, 02/12/2026, 00:00, 1441, NORMAL, 20.05",
        "PW080, 31/12/2026, 08:00, 1441, AMBAS_NULAS, EXC",
        "PW081, 01/01/2027, 12:00, 1441, SALIDA_NULA, EXC",
        "PW082, 01/12/2026, 18:00, 1441, ENTRADA_NULA, EXC",
        "PW083, 02/12/2026, 23:30, 1441, NORMAL, 20.05",
        "PW084, 31/12/2026, 23:59, 1441, AMBAS_NULAS, EXC",
        "PW085, 31/12/2026, 00:00, 1500, ENTRADA_NULA, EXC",
        "PW086, 01/01/2027, 08:00, 1500, NORMAL, 23.00",
        "PW087, 01/12/2026, 12:00, 1500, AMBAS_NULAS, EXC",
        "PW088, 02/12/2026, 18:00, 1500, SALIDA_NULA, EXC",
        "PW089, 31/12/2026, 23:30, 1500, ENTRADA_NULA, EXC",
        "PW090, 01/01/2027, 23:59, 1500, NORMAL, 23.00",
        "PW091, 01/01/2027, 00:00, 2880, SALIDA_NULA, EXC",
        "PW092, 01/12/2026, 08:00, 2880, ENTRADA_NULA, EXC",
        "PW093, 02/12/2026, 12:00, 2880, NORMAL, 40.00",
        "PW094, 31/12/2026, 18:00, 2880, AMBAS_NULAS, EXC",
        "PW095, 01/01/2027, 23:30, 2880, SALIDA_NULA, EXC",
        "PW096, 01/12/2026, 23:59, 2880, ENTRADA_NULA, EXC"
    })
    void pairwise(String caso, String fecha, String hora, long minutos, String referencias, String esperado) {
        comprobarCaso(fecha, hora, minutos, referencias, esperado);
    }

    // ================= APARTADO 8: COBERTURA DE DECISIONES =================

    @Test
    @DisplayName("DC01: entrada = salida -> 0,00 € (D1 F, D2 F, D3 F)")
    void dc01() {
        assertEquals(new BigDecimal("0.00"),
                parking.calcularCoste(fecha("01/12/2026 08:00"), fecha("01/12/2026 08:00")));
    }

    @Test
    @DisplayName("DC02: entrada nula -> excepción (D1 V por entrada)")
    void dc02() {
        LocalDateTime salida = fecha("01/12/2026 08:00");
        assertThrows(EstanciaInvalidaException.class, () -> parking.calcularCoste(null, salida));
    }

    @Test
    @DisplayName("DC03: salida nula -> excepción (D1 V por salida)")
    void dc03() {
        LocalDateTime entrada = fecha("01/12/2026 08:00");
        assertThrows(EstanciaInvalidaException.class, () -> parking.calcularCoste(entrada, null));
    }

    @Test
    @DisplayName("DC04: salida anterior a la entrada -> excepción (D2 V)")
    void dc04() {
        LocalDateTime entrada = fecha("02/12/2026 08:00");
        LocalDateTime salida = fecha("01/12/2026 08:00");
        assertThrows(EstanciaInvalidaException.class, () -> parking.calcularCoste(entrada, salida));
    }

    @Test
    @DisplayName("DC05: 31 minutos -> 0,05 € (D3 V->F, D4 primer bloque)")
    void dc05() {
        assertEquals(new BigDecimal("0.05"),
                parking.calcularCoste(fecha("01/12/2026 08:00"), fecha("01/12/2026 08:31")));
    }

    @Test
    @DisplayName("DC06: 25 horas -> 23,00 € (D4 segundo bloque, primerDia F)")
    void dc06() {
        assertEquals(new BigDecimal("23.00"),
                parking.calcularCoste(fecha("01/12/2026 08:00"), fecha("02/12/2026 09:00")));
    }

    // ================= APARTADO 9: COBERTURA MC/DC (D1 = entrada nula O salida nula) =================

    @Test
    @DisplayName("MC01: A=F, B=F -> D1 F, se calcula la tarifa")
    void mc01() {
        assertEquals(new BigDecimal("1.50"),
                parking.calcularCoste(fecha("01/12/2026 08:00"), fecha("01/12/2026 09:00")));
    }

    @Test
    @DisplayName("MC02: A=V, B=F -> D1 V, excepción (independencia de A frente a MC01)")
    void mc02() {
        LocalDateTime salida = fecha("01/12/2026 09:00");
        assertThrows(EstanciaInvalidaException.class, () -> parking.calcularCoste(null, salida));
    }

    @Test
    @DisplayName("MC03: A=F, B=V -> D1 V, excepción (independencia de B frente a MC01)")
    void mc03() {
        LocalDateTime entrada = fecha("01/12/2026 08:00");
        assertThrows(EstanciaInvalidaException.class, () -> parking.calcularCoste(entrada, null));
    }
}
