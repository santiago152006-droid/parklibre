package parklibre.patron;

import java.time.LocalDateTime;

import parklibre.excepciones.IdentificadorInvalidoException;
import parklibre.excepciones.IngresoInvalidoException;
import parklibre.excepciones.PropietarioInvalidoException;
import parklibre.excepciones.SalidaInvalidaException;
import parklibre.modelo.Bicicleta;
import parklibre.modelo.Carro;
import parklibre.modelo.Moto;
import parklibre.modelo.TipoVehiculo;
import parklibre.modelo.Vehiculo;

/**
 * Patrón FACTORY METHOD.
 *
 * Crea el vehículo de la subclase correcta a partir del tipo. Es la ÚNICA clase del proyecto
 * que hace new Carro(...), new Moto(...) o new Bicicleta(...). Se usa en los dos flujos:
 * <ul>
 *   <li>al registrar o editar desde la ventana (ParqueaderoServicio.registrar / actualizar), y</li>
 *   <li>al reconstruir los vehículos leídos de la base de datos (VehiculoDAOJdbc.mapear).</li>
 * </ul>
 * El resto del programa trabaja con la clase abstracta Vehiculo.
 *
 * @author Santiago Rodriguez
 */
public final class VehiculoFactory {

    private VehiculoFactory() {
        // clase utilitaria: no se instancia
    }

    /**
     * Factory method: devuelve un Carro, una Moto o una Bicicleta según el tipo.
     *
     * @param lavado solo aplica a los tipos Lavable (Carro y Moto); la bicicleta no tiene lavado.
     */
    public static Vehiculo crearVehiculo(TipoVehiculo tipo, String identificador, String propietario,
                                         LocalDateTime fechaIngreso, LocalDateTime fechaSalida,
                                         boolean lavado)
            throws IdentificadorInvalidoException, PropietarioInvalidoException,
                   IngresoInvalidoException, SalidaInvalidaException {
        if (tipo == null) {
            throw new IllegalArgumentException("Debe elegir el tipo de vehículo.");
        }
        return switch (tipo) {
            case CARRO -> new Carro(identificador, propietario, fechaIngreso, fechaSalida, lavado);
            case MOTO -> new Moto(identificador, propietario, fechaIngreso, fechaSalida, lavado);
            case BICICLETA -> new Bicicleta(identificador, propietario, fechaIngreso, fechaSalida);
        };
    }
}
