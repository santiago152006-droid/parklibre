package parklibre.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;

import parklibre.excepciones.PersistenciaException;

/**
 * Clase de conexión a la base de datos SQLite (archivo parklibre.db en la carpeta del proyecto).
 * Las tablas se crean con las mismas sentencias del script bd/parklibre.sql.
 *
 * @author Santiago Rodriguez
 */
public class ConexionBD {

    private static final String DRIVER = "org.sqlite.JDBC";

    /** Mismas sentencias del archivo bd/parklibre.sql. */
    private static final String[] SCRIPT = {
        """
        CREATE TABLE IF NOT EXISTS tipo_vehiculo (
            codigo  TEXT PRIMARY KEY,
            nombre  TEXT NOT NULL UNIQUE
        )""",
        """
        INSERT OR IGNORE INTO tipo_vehiculo (codigo, nombre) VALUES
            ('CARRO', 'Carro'), ('MOTO', 'Moto'), ('BICICLETA', 'Bicicleta')""",
        """
        CREATE TABLE IF NOT EXISTS vehiculo (
            id             INTEGER PRIMARY KEY AUTOINCREMENT,
            tipo           TEXT    NOT NULL,
            identificador  TEXT    NOT NULL,
            propietario    TEXT    NOT NULL,
            fecha_ingreso  TEXT    NOT NULL,
            fecha_salida   TEXT,
            lavado         INTEGER NOT NULL DEFAULT 0 CHECK (lavado IN (0, 1)),
            CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (tipo) REFERENCES tipo_vehiculo (codigo),
            CONSTRAINT ck_salida_posterior CHECK (fecha_salida IS NULL OR fecha_salida > fecha_ingreso)
        )""",
        """
        CREATE UNIQUE INDEX IF NOT EXISTS ux_vehiculo_dentro
            ON vehiculo (identificador) WHERE fecha_salida IS NULL"""
    };

    private final String url;

    public ConexionBD(String archivo) {
        this.url = "jdbc:sqlite:" + archivo;
    }

    /** Abre una conexión nueva. Quien la pide la cierra con try-con-recursos. */
    public Connection abrir() throws SQLException {
        Properties propiedades = new Properties();
        propiedades.setProperty("foreign_keys", "true");   // activa las llaves foráneas en SQLite
        return DriverManager.getConnection(url, propiedades);
    }

    /** Crea las tablas si no existen. */
    public void crearTablas() throws PersistenciaException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new PersistenciaException("No se encontró el driver de SQLite. Verifique que "
                    + "lib/sqlite-jdbc-3.46.1.3.jar esté en las librerías del proyecto.", e);
        }
        try (Connection conexion = abrir()) {
            for (String sentencia : SCRIPT) {
                try (PreparedStatement ps = conexion.prepareStatement(sentencia)) {
                    ps.execute();
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo crear la base de datos: " + e.getMessage(), e);
        }
    }
}
