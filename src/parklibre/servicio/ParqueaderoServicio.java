package parklibre.servicio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import parklibre.excepciones.IdentificadorInvalidoException;
import parklibre.excepciones.IngresoInvalidoException;
import parklibre.excepciones.PersistenciaException;
import parklibre.excepciones.PropietarioInvalidoException;
import parklibre.excepciones.SalidaInvalidaException;
import parklibre.excepciones.VehiculoYaDentroException;
import parklibre.modelo.RecaudoPorTipo;
import parklibre.modelo.TipoVehiculo;
import parklibre.modelo.Vehiculo;
import parklibre.patron.VehiculoFactory;
import parklibre.persistencia.VehiculoDAO;

/**
 * Reglas de negocio del parqueadero. La ventana usa esta clase para todo; esta clase usa
 * la fábrica para crear los vehículos y el DAO para guardarlos y consultarlos.
 *
 * @author Santiago Rodriguez
 */
public class ParqueaderoServicio {

    private final VehiculoDAO dao;

    public ParqueaderoServicio(VehiculoDAO dao) {
        this.dao = dao;
    }

    /**
     * Registra un vehículo nuevo. La salida puede ser null (el vehículo queda dentro).
     * Lanza VehiculoYaDentroException si ese identificador está dentro y no ha salido.
     */
    public Vehiculo registrar(TipoVehiculo tipo, String identificador, String propietario,
                              LocalDateTime ingreso, LocalDateTime salida, boolean lavado)
            throws IdentificadorInvalidoException, PropietarioInvalidoException, IngresoInvalidoException,
                   SalidaInvalidaException, VehiculoYaDentroException, PersistenciaException {
        Vehiculo vehiculo = VehiculoFactory.crearVehiculo(tipo, identificador, propietario, ingreso, salida, lavado);
        Vehiculo dentro = dao.buscarDentroPorIdentificador(vehiculo.getIdentificador());
        if (dentro != null) {
            throw new VehiculoYaDentroException("El vehículo " + vehiculo.getIdentificador()
                    + " ya está dentro del parqueadero (ingresó el "
                    + dentro.getFechaIngreso().format(Vehiculo.FORMATO_FECHA)
                    + ") y no ha registrado su salida.");
        }
        dao.insertar(vehiculo);
        return vehiculo;
    }

    /** Guarda los cambios de un registro existente (puede cambiar incluso de tipo). */
    public Vehiculo actualizar(int id, TipoVehiculo tipo, String identificador, String propietario,
                               LocalDateTime ingreso, LocalDateTime salida, boolean lavado)
            throws IdentificadorInvalidoException, PropietarioInvalidoException, IngresoInvalidoException,
                   SalidaInvalidaException, VehiculoYaDentroException, PersistenciaException {
        Vehiculo vehiculo = VehiculoFactory.crearVehiculo(tipo, identificador, propietario, ingreso, salida, lavado);
        vehiculo.setId(id);
        if (vehiculo.estaDentro()) {
            Vehiculo dentro = dao.buscarDentroPorIdentificador(vehiculo.getIdentificador());
            if (dentro != null && dentro.getId() != id) {
                throw new VehiculoYaDentroException("El vehículo " + vehiculo.getIdentificador()
                        + " ya tiene otro registro dentro del parqueadero (N° " + dentro.getId() + ").");
            }
        }
        dao.actualizar(vehiculo);
        return vehiculo;
    }

    /** Registra la salida del registro indicado y devuelve el vehículo con su cobro calculado. */
    public Vehiculo registrarSalida(int id, LocalDateTime salida)
            throws SalidaInvalidaException, PersistenciaException {
        Vehiculo vehiculo = buscar(id);
        vehiculo.registrarSalida(salida);
        dao.actualizar(vehiculo);
        return vehiculo;
    }

    public void eliminar(int id) throws PersistenciaException {
        dao.eliminar(id);
    }

    public Vehiculo buscar(int id) throws PersistenciaException {
        Vehiculo vehiculo = dao.buscarPorId(id);
        if (vehiculo == null) {
            throw new PersistenciaException("El registro N° " + id + " no existe.");
        }
        return vehiculo;
    }

    public List<Vehiculo> listarTodos() throws PersistenciaException {
        return dao.listarTodos();
    }

    /** Consulta a): vehículos que están dentro en este momento. */
    public List<Vehiculo> vehiculosDentro() throws PersistenciaException {
        return dao.listarDentro();
    }

    /**
     * Consulta b): total recaudado por tipo de vehículo en el día dado.
     * Se cobra al salir, por eso cuenta la fecha de salida.
     */
    public List<RecaudoPorTipo> recaudoPorTipo(LocalDate dia) throws PersistenciaException {
        Map<TipoVehiculo, RecaudoPorTipo> recaudos = new EnumMap<>(TipoVehiculo.class);
        for (TipoVehiculo tipo : TipoVehiculo.values()) {
            recaudos.put(tipo, new RecaudoPorTipo(tipo));
        }
        for (Vehiculo vehiculo : dao.listarSalidasDelDia(dia)) {
            recaudos.get(vehiculo.getTipo()).agregar(vehiculo);
        }
        return new ArrayList<>(recaudos.values());
    }
}
