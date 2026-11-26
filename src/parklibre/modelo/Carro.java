package parklibre.modelo;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

import parklibre.excepciones.IdentificadorInvalidoException;
import parklibre.excepciones.IngresoInvalidoException;
import parklibre.excepciones.PropietarioInvalidoException;
import parklibre.excepciones.SalidaInvalidaException;

/**
 * Carro: identificador con tres letras y tres números (ej. ABC123).
 * Tarifa: $3.000 por hora, con un máximo de $25.000 por cada bloque de 24 horas.
 * Implementa {@link Lavable}: el lavado cuesta $15.000.
 *
 * Solo la fábrica (parklibre.patron.VehiculoFactory) crea objetos de esta clase.
 *
 * @author Santiago Rodriguez
 */
public class Carro extends Vehiculo implements Lavable {

    private static final Pattern FORMATO = Pattern.compile("[A-Z]{3}[0-9]{3}");
    private static final long TARIFA_HORA = 3_000;
    private static final long MAXIMO_BLOQUE_24H = 25_000;
    private static final long VALOR_LAVADO = 15_000;

    private boolean lavadoSolicitado;

    public Carro(String identificador, String propietario, LocalDateTime fechaIngreso,
            LocalDateTime fechaSalida, boolean lavadoSolicitado)
            throws IdentificadorInvalidoException, PropietarioInvalidoException,
                   IngresoInvalidoException, SalidaInvalidaException {
        super(identificador, propietario, fechaIngreso, fechaSalida);
        this.lavadoSolicitado = lavadoSolicitado;
    }

    @Override
    public TipoVehiculo getTipo() {
        return TipoVehiculo.CARRO;
    }

    @Override
    protected boolean tieneFormatoValido(String identificador) {
        return FORMATO.matcher(identificador).matches();
    }

    @Override
    public String getDescripcionFormato() {
        return "tres letras y tres números (ej. ABC123)";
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
