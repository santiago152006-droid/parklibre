package parklibre.excepciones;

/**
 * Se lanza cuando la fecha y hora de salida es anterior o igual a la de ingreso.
 *
 * @author Santiago Rodriguez
 */
public class SalidaInvalidaException extends ParqueaderoException {

    private static final long serialVersionUID = 1L;

    public SalidaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
