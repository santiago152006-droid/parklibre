package parklibre;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import parklibre.excepciones.PersistenciaException;
import parklibre.persistencia.ConexionBD;
import parklibre.persistencia.VehiculoDAOJdbc;
import parklibre.servicio.ParqueaderoServicio;
import parklibre.vista.VentanaPrincipal;

/**
 * Punto de entrada de la aplicación Parqueadero ParkLibre.
 *
 * @author Santiago Rodriguez
 */
public class App {

    /** Archivo de la base de datos SQLite (se crea en la carpeta del proyecto). */
    private static final String ARCHIVO_BD = "parklibre.db";

    public static void main(String[] args) {
        // Cualquier error inesperado se muestra como mensaje y la aplicación sigue abierta.
        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(null, "Error inesperado: " + error, "Error",
                        JOptionPane.ERROR_MESSAGE)));

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // si falla se usa el aspecto por defecto de Java
            }
            ConexionBD conexion = new ConexionBD(ARCHIVO_BD);
            ParqueaderoServicio servicio = new ParqueaderoServicio(new VehiculoDAOJdbc(conexion));
            VentanaPrincipal ventana = new VentanaPrincipal(servicio);
            ventana.setVisible(true);
            try {
                conexion.crearTablas();
                ventana.refrescarTodo();   // carga lo guardado (los datos siguen al cerrar y abrir)
            } catch (PersistenciaException e) {
                ventana.mostrarError(e);
            }
        });
    }
}
