package parklibre.excepciones;

/**
 * Se lanza cuando el identificador no cumple el formato de su tipo de vehículo.
 *
 * @author Santiago Rodriguez
 */
public class IdentificadorInvalidoException extends ParqueaderoException {

    private static final long serialVersionUID = 1L;

    public IdentificadorInvalidoException(String mensaje) {
        super(mensaje);
    }
}
