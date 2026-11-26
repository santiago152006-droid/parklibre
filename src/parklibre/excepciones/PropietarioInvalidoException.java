package parklibre.excepciones;

/**
 * Se lanza cuando no se escribe el nombre del propietario.
 *
 * @author Santiago Rodriguez
 */
public class PropietarioInvalidoException extends ParqueaderoException {

    private static final long serialVersionUID = 1L;

    public PropietarioInvalidoException(String mensaje) {
        super(mensaje);
    }
}
