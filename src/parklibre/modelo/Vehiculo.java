package parklibre.modelo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import parklibre.excepciones.IdentificadorInvalidoException;
import parklibre.excepciones.IngresoInvalidoException;
import parklibre.excepciones.PropietarioInvalidoException;
import parklibre.excepciones.SalidaInvalidaException;

/**
 * Clase abstracta base de los vehículos del parqueadero.
 * Cada objeto es un registro: un ingreso y, cuando ocurre, su salida.
 *
 * Los atributos son privados y cada setter valida ANTES de modificar el objeto,
 * lanzando una excepción propia. El cobro se resuelve con polimorfismo: cada subclase
 * implementa {@link #calcularCobroParqueo(long)} y, si es Lavable, {@link #calcularLavado()}.
 *
 * @author Santiago Rodriguez
 */
public abstract class Vehiculo {

    /** Formato de fecha y hora usado en toda la aplicación (y en la base de datos). */
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Minutos de un bloque de 24 horas. */
    protected static final long MINUTOS_BLOQUE_24H = 24 * 60;

    private int id;                       // llave en la base de datos (0 = aún no guardado)
    private String identificador;         // siempre en mayúsculas
    private String propietario;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;    // null mientras el vehículo está dentro

    protected Vehiculo(String identificador, String propietario, LocalDateTime fechaIngreso,
                       LocalDateTime fechaSalida)
            throws IdentificadorInvalidoException, PropietarioInvalidoException,
                   IngresoInvalidoException, SalidaInvalidaException {
        setIdentificador(identificador);
        setPropietario(propietario);
        setFechaIngreso(fechaIngreso);
        setFechaSalida(fechaSalida);
    }

    // ===================== Métodos que define cada subclase (polimorfismo) =====================

    /** Tipo del vehículo. */
    public abstract TipoVehiculo getTipo();

    /** Indica si el identificador (ya en mayúsculas) cumple el formato del tipo. */
    protected abstract boolean tieneFormatoValido(String identificador);

    /** Descripción del formato del identificador, para los mensajes de error. */
    public abstract String getDescripcionFormato();

    /** Valor del parqueo para una estadía de la duración indicada, según la tarifa del tipo. */
    protected abstract long calcularCobroParqueo(long minutos);

    /**
     * Valor del lavado. Por defecto es 0: solo los vehículos Lavable (Carro y Moto)
     * redefinen este método.
     */
    public long calcularLavado() {
        return 0;
    }

    /** Indica si se pidió lavado. Por defecto false (la bicicleta no tiene lavado). */
    public boolean isLavadoSolicitado() {
        return false;
    }

    // ===================== Cálculo del cobro =====================

    /** Valor del parqueo. Es 0 mientras el vehículo está dentro (aún no se cobra). */
    public final long calcularParqueo() {
        if (estaDentro()) {
            return 0;
        }
        return calcularCobroParqueo(getMinutosEstadia());
    }

    /** Total a pagar = parqueo + lavado (si se pidió). */
    public final long calcularTotal() {
        return calcularParqueo() + calcularLavado();
    }

    /** Toda fracción de hora se cobra como hora completa. */
    protected static long horasCobradas(long minutos) {
        return (minutos + 59) / 60;
    }

    /**
     * Cobro por hora con máximo por cada bloque de 24 horas: cada bloque completo se cobra
     * al máximo y las horas restantes con la tarifa por hora, sin superar el máximo.
     */
    protected static long cobroConMaximoPorBloque(long minutos, long tarifaHora, long maximoBloque) {
        long bloquesCompletos = minutos / MINUTOS_BLOQUE_24H;
        long minutosRestantes = minutos % MINUTOS_BLOQUE_24H;
        long cobroRestante = Math.min(horasCobradas(minutosRestantes) * tarifaHora, maximoBloque);
        return bloquesCompletos * maximoBloque + cobroRestante;
    }

    /** Minutos entre el ingreso y la salida (0 si aún está dentro). */
    public long getMinutosEstadia() {
        if (estaDentro()) {
            return 0;
        }
        return Duration.between(fechaIngreso, fechaSalida).toMinutes();
    }

    public boolean estaDentro() {
        return fechaSalida == null;
    }

    /** Registra la salida del vehículo (la fecha es obligatoria y debe ser posterior al ingreso). */
    public void registrarSalida(LocalDateTime salida) throws SalidaInvalidaException {
        if (salida == null) {
            throw new SalidaInvalidaException("Debe indicar la fecha y hora de salida.");
        }
        setFechaSalida(salida);
    }

    // ===================== Setters con validación =====================

    public void setIdentificador(String identificador) throws IdentificadorInvalidoException {
        String escrito = identificador == null ? "" : identificador.trim();
        String valor = escrito.toUpperCase(Locale.ROOT);   // se guarda siempre en mayúsculas
        if (!tieneFormatoValido(valor)) {
            throw new IdentificadorInvalidoException("El identificador \"" + escrito + "\" no es válido para "
                    + getTipo().getNombre() + ". Debe tener " + getDescripcionFormato() + ".");
        }
        this.identificador = valor;
    }

    public void setPropietario(String propietario) throws PropietarioInvalidoException {
        if (propietario == null || propietario.isBlank()) {
            throw new PropietarioInvalidoException("Debe escribir el nombre del propietario.");
        }
        this.propietario = propietario.trim();
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso)
            throws IngresoInvalidoException, SalidaInvalidaException {
        if (fechaIngreso == null) {
            throw new IngresoInvalidoException("Debe indicar la fecha y hora de ingreso.");
        }
        LocalDateTime valor = fechaIngreso.truncatedTo(ChronoUnit.MINUTES);
        validarSalidaPosterior(valor, fechaSalida);
        this.fechaIngreso = valor;
    }

    /** Asigna la salida; null significa que el vehículo sigue dentro. */
    public void setFechaSalida(LocalDateTime fechaSalida) throws SalidaInvalidaException {
        LocalDateTime valor = fechaSalida == null ? null : fechaSalida.truncatedTo(ChronoUnit.MINUTES);
        validarSalidaPosterior(fechaIngreso, valor);
        this.fechaSalida = valor;
    }

    private void validarSalidaPosterior(LocalDateTime ingreso, LocalDateTime salida)
            throws SalidaInvalidaException {
        if (salida != null && !salida.isAfter(ingreso)) {
            throw new SalidaInvalidaException("La salida (" + salida.format(FORMATO_FECHA) + ") del vehículo "
                    + identificador + " debe ser posterior a su ingreso (" + ingreso.format(FORMATO_FECHA) + ").");
        }
    }

    public void setId(int id) {
        this.id = id;
    }

    // ===================== Getters =====================

    public int getId() {
        return id;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getPropietario() {
        return propietario;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    @Override
    public String toString() {
        return getTipo().getNombre() + " " + identificador + " (" + propietario + ")";
    }
}
