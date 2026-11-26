package parklibre.excepciones;

/**
 * Se lanza cuando se intenta ingresar un vehículo que todavía no ha salido.
 *
 * @author Santiago Rodriguez
 */
public class VehiculoYaDentroException extends ParqueaderoException {

    private static final long serialVersionUID = 1L;

    public VehiculoYaDentroException(String mensaje) {
        super(mensaje);
    }
}
