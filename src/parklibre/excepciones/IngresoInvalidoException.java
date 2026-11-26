package parklibre.excepciones;

/**
 * Se lanza cuando falta la fecha y hora de ingreso.
 *
 * @author Santiago Rodriguez
 */
public class IngresoInvalidoException extends ParqueaderoException {

    private static final long serialVersionUID = 1L;

    public IngresoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
