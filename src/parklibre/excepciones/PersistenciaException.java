package parklibre.excepciones;

/**
 * Envuelve los errores de la base de datos (SQLException) para mostrarlos en la ventana
 * sin cerrar la aplicación.
 *
 * @author Santiago Rodriguez
 */
public class PersistenciaException extends ParqueaderoException {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
