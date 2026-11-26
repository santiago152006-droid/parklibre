package parklibre.excepciones;

/**
 * Excepción base de la aplicación ParkLibre. Todas las excepciones propias heredan de ella,
 * así la ventana puede mostrarlas como mensaje sin cerrarse.
 *
 * @author Santiago Rodriguez
 */
public abstract class ParqueaderoException extends Exception {

    private static final long serialVersionUID = 1L;

    protected ParqueaderoException(String mensaje) {
        super(mensaje);
    }

    protected ParqueaderoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
