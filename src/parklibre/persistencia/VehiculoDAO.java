package parklibre.persistencia;

import java.time.LocalDate;
import java.util.List;

import parklibre.excepciones.PersistenciaException;
import parklibre.modelo.Vehiculo;

/**
 * Interfaz de acceso a datos (DAO) de los vehículos.
 *
 * @author Santiago Rodriguez
 */
public interface VehiculoDAO {

    void insertar(Vehiculo vehiculo) throws PersistenciaException;

    void actualizar(Vehiculo vehiculo) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    /** Devuelve el registro con ese id, o null si no existe. */
    Vehiculo buscarPorId(int id) throws PersistenciaException;

    List<Vehiculo> listarTodos() throws PersistenciaException;

    /** Consulta a): vehículos que están dentro en este momento (sin fecha de salida). */
    List<Vehiculo> listarDentro() throws PersistenciaException;

    /** Devuelve el registro de ese identificador que todavía no ha salido, o null. */
    Vehiculo buscarDentroPorIdentificador(String identificador) throws PersistenciaException;

    /** Consulta b): registros cuya salida (momento del cobro) fue en el día indicado. */
    List<Vehiculo> listarSalidasDelDia(LocalDate dia) throws PersistenciaException;
}
