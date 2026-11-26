package parklibre.excepciones;

/**
 * Se lanza cuando una fecha escrita en la ventana no tiene el formato aaaa-mm-dd hh:mm.
 *
 * @author Santiago Rodriguez
 */
public class FechaInvalidaException extends ParqueaderoException {

    private static final long serialVersionUID = 1L;

    public FechaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
