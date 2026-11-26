package parklibre.modelo;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

import parklibre.excepciones.IdentificadorInvalidoException;
import parklibre.excepciones.IngresoInvalidoException;
import parklibre.excepciones.PropietarioInvalidoException;
import parklibre.excepciones.SalidaInvalidaException;

/**
 * Moto: identificador con tres letras, dos números y una letra (ej. XYZ12D).
 * Tarifa: $1.500 por hora, con un máximo de $12.000 por cada bloque de 24 horas.
 * Implementa {@link Lavable}: el lavado cuesta $8.000.
 *
 * Solo la fábrica (parklibre.patron.VehiculoFactory) crea objetos de esta clase.
 *
 * @author Santiago Rodriguez
 */
public class Moto extends Vehiculo implements Lavable {

    private static final Pattern FORMATO = Pattern.compile("[A-Z]{3}[0-9]{2}[A-Z]");
    private static final long TARIFA_HORA = 1_500;
    private static final long MAXIMO_BLOQUE_24H = 12_000;
    private static final long VALOR_LAVADO = 8_000;

    private boolean lavadoSolicitado;

    public Moto(String identificador, String propietario, LocalDateTime fechaIngreso,
            LocalDateTime fechaSalida, boolean lavadoSolicitado)
            throws IdentificadorInvalidoException, PropietarioInvalidoException,
                   IngresoInvalidoException, SalidaInvalidaException {
        super(identificador, propietario, fechaIngreso, fechaSalida);
        this.lavadoSolicitado = lavadoSolicitado;
    }

    @Override
    public TipoVehiculo getTipo() {
        return TipoVehiculo.MOTO;
    }

    @Override
    protected boolean tieneFormatoValido(String identificador) {
        return FORMATO.matcher(identificador).matches();
    }

    @Override
    public String getDescripcionFormato() {
        return "tres letras, dos números y una letra (ej. XYZ12D)";
    }

    @Override
    protected long calcularCobroParqueo(long minutos) {
        return cobroConMaximoPorBloque(minutos, TARIFA_HORA, MAXIMO_BLOQUE_24H);
    }

    @Override
    public long getValorLavado() {
        return VALOR_LAVADO;
    }

    @Override
    public long calcularLavado() {
        return lavadoSolicitado ? getValorLavado() : 0;
    }

    @Override
    public boolean isLavadoSolicitado() {
        return lavadoSolicitado;
    }

    public void setLavadoSolicitado(boolean lavadoSolicitado) {
        this.lavadoSolicitado = lavadoSolicitado;
    }
}
