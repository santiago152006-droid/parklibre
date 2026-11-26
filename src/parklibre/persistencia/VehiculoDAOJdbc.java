package parklibre.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import parklibre.excepciones.ParqueaderoException;
import parklibre.excepciones.PersistenciaException;
import parklibre.modelo.TipoVehiculo;
import parklibre.modelo.Vehiculo;
import parklibre.patron.VehiculoFactory;

/**
 * Implementación JDBC del DAO. Todas las sentencias usan PreparedStatement y las conexiones
 * se cierran con try-con-recursos. Los SQLException se convierten en PersistenciaException.
 * Cada fila leída se reconstruye con {@link VehiculoFactory} en su subclase correcta.
 *
 * @author Santiago Rodriguez
 */
public class VehiculoDAOJdbc implements VehiculoDAO {

    private static final String COLUMNAS =
            "id, tipo, identificador, propietario, fecha_ingreso, fecha_salida, lavado";

    private static final String SQL_INSERTAR =
            "INSERT INTO vehiculo (tipo, identificador, propietario, fecha_ingreso, fecha_salida, lavado) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE vehiculo SET tipo = ?, identificador = ?, propietario = ?, fecha_ingreso = ?, "
            + "fecha_salida = ?, lavado = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM vehiculo WHERE id = ?";
    private static final String SQL_POR_ID = "SELECT " + COLUMNAS + " FROM vehiculo WHERE id = ?";
    private static final String SQL_TODOS =
            "SELECT " + COLUMNAS + " FROM vehiculo ORDER BY fecha_ingreso, id";
    private static final String SQL_DENTRO =
            "SELECT " + COLUMNAS + " FROM vehiculo WHERE fecha_salida IS NULL ORDER BY fecha_ingreso, id";
    private static final String SQL_DENTRO_POR_IDENTIFICADOR =
            "SELECT " + COLUMNAS + " FROM vehiculo WHERE fecha_salida IS NULL AND identificador = ?";
    private static final String SQL_SALIDAS_DEL_DIA =
            "SELECT " + COLUMNAS + " FROM vehiculo WHERE fecha_salida >= ? AND fecha_salida < ? "
            + "ORDER BY fecha_salida, id";

    private final ConexionBD conexionBD;

    public VehiculoDAOJdbc(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        try (Connection c = conexionBD.abrir();
             PreparedStatement ps = c.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            llenarParametros(ps, vehiculo);
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    vehiculo.setId(llaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        try (Connection c = conexionBD.abrir(); PreparedStatement ps = c.prepareStatement(SQL_ACTUALIZAR)) {
            llenarParametros(ps, vehiculo);
            ps.setInt(7, vehiculo.getId());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El registro N° " + vehiculo.getId() + " ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el vehículo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection c = conexionBD.abrir(); PreparedStatement ps = c.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El registro N° " + id + " ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el registro: " + e.getMessage(), e);
        }
    }

    @Override
    public Vehiculo buscarPorId(int id) throws PersistenciaException {
        List<Vehiculo> lista = consultar(SQL_POR_ID, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<Vehiculo> listarTodos() throws PersistenciaException {
        return consultar(SQL_TODOS);
    }

    @Override
    public List<Vehiculo> listarDentro() throws PersistenciaException {
        return consultar(SQL_DENTRO);
    }

    @Override
    public Vehiculo buscarDentroPorIdentificador(String identificador) throws PersistenciaException {
        List<Vehiculo> lista = consultar(SQL_DENTRO_POR_IDENTIFICADOR, identificador);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<Vehiculo> listarSalidasDelDia(LocalDate dia) throws PersistenciaException {
        String desde = dia.atStartOfDay().format(Vehiculo.FORMATO_FECHA);
        String hasta = dia.plusDays(1).atStartOfDay().format(Vehiculo.FORMATO_FECHA);
        return consultar(SQL_SALIDAS_DEL_DIA, desde, hasta);
    }

    // ------------------------------------------------------------------ apoyo

    private void llenarParametros(PreparedStatement ps, Vehiculo v) throws SQLException {
        ps.setString(1, v.getTipo().name());
        ps.setString(2, v.getIdentificador());
        ps.setString(3, v.getPropietario());
        ps.setString(4, v.getFechaIngreso().format(Vehiculo.FORMATO_FECHA));
        ps.setString(5, v.estaDentro() ? null : v.getFechaSalida().format(Vehiculo.FORMATO_FECHA));
        ps.setInt(6, v.isLavadoSolicitado() ? 1 : 0);
    }

    private List<Vehiculo> consultar(String sql, Object... parametros) throws PersistenciaException {
        List<Vehiculo> lista = new ArrayList<>();
        try (Connection c = conexionBD.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la base de datos: " + e.getMessage(), e);
        }
        return lista;
    }

    /** Reconstruye el objeto de su tipo correcto (Carro, Moto o Bicicleta) usando la fábrica. */
    private Vehiculo mapear(ResultSet rs) throws SQLException, PersistenciaException {
        int id = rs.getInt("id");
        try {
            Vehiculo vehiculo = VehiculoFactory.crearVehiculo(
                    TipoVehiculo.valueOf(rs.getString("tipo")),
                    rs.getString("identificador"),
                    rs.getString("propietario"),
                    leerFecha(rs.getString("fecha_ingreso")),
                    leerFecha(rs.getString("fecha_salida")),
                    rs.getInt("lavado") == 1);
            vehiculo.setId(id);
            return vehiculo;
        } catch (ParqueaderoException | IllegalArgumentException | DateTimeException e) {
            throw new PersistenciaException("El registro N° " + id + " de la base de datos tiene datos inválidos: "
                    + e.getMessage(), e);
        }
    }

    private static LocalDateTime leerFecha(String texto) {
        return texto == null ? null : LocalDateTime.parse(texto, Vehiculo.FORMATO_FECHA);
    }
}
