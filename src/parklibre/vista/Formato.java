package parklibre.vista;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.Locale;

import parklibre.modelo.Vehiculo;

/**
 * Utilidades para mostrar valores en pantalla (pesos, fechas y duraciones).
 *
 * @author Santiago Rodriguez
 */
public final class Formato {

    private static final DecimalFormat PESOS;

    static {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.ROOT);
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        PESOS = new DecimalFormat("$#,##0", simbolos);
    }

    private Formato() {
    }

    /** Ej.: 27000 -> "$27.000". */
    public static String pesos(long valor) {
        return PESOS.format(valor);
    }

    /** Ej.: "2026-11-20 08:10" (vacío si la fecha es null). */
    public static String fecha(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.format(Vehiculo.FORMATO_FECHA);
    }

    /** Ej.: 185 -> "3 h 5 min". */
    public static String duracion(long minutos) {
        return (minutos / 60) + " h " + (minutos % 60) + " min";
    }
}
