package parklibre.modelo;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

import parklibre.excepciones.IdentificadorInvalidoException;
import parklibre.excepciones.IngresoInvalidoException;
import parklibre.excepciones.PropietarioInvalidoException;
import parklibre.excepciones.SalidaInvalidaException;

/**
 * Bicicleta: identificador BIC- y cuatro números.
 * Tarifa: los primeros 30 minutos son gratis; después, $500 por hora contada desde el ingreso.
 * Sin máximo. NO implementa Lavable.
 *
 * Solo la fábrica (parklibre.patron.VehiculoFactory) crea objetos de esta clase.
 *
 * @author Santiago Rodriguez
 */
public class Bicicleta extends Vehiculo {

    private static final Pattern FORMATO = Pattern.compile("BIC-[0-9]{4}");
    private static final long MINUTOS_GRATIS = 30;
    private static final long TARIFA_HORA = 500;

    public Bicicleta(String identificador, String propietario, LocalDateTime fechaIngreso,
                     LocalDateTime fechaSalida)
            throws IdentificadorInvalidoException, PropietarioInvalidoException,
                   IngresoInvalidoException, SalidaInvalidaException {
        super(identificador, propietario, fechaIngreso, fechaSalida);
    }

    @Override
    public TipoVehiculo getTipo() {
        return TipoVehiculo.BICICLETA;
    }

    @Override
    protected boolean tieneFormatoValido(String identificador) {
        return FORMATO.matcher(identificador).matches();
    }

    @Override
    public String getDescripcionFormato() {
        return "BIC- y cuatro números (ej. BIC-0042)";
    }

    @Override
    protected long calcularCobroParqueo(long minutos) {
        if (minutos <= MINUTOS_GRATIS) {
            return 0;
        }
        return horasCobradas(minutos) * TARIFA_HORA;
    }
}
