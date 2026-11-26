package parklibre.vista;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import parklibre.modelo.Vehiculo;

/**
 * Modelo de la tabla de registros: muestra cada vehículo con su tipo y su valor calculado.
 * Los valores salen de los métodos polimórficos del modelo (calcularParqueo, calcularLavado,
 * calcularTotal); la tabla no calcula nada.
 *
 * @author Santiago Rodriguez
 */
public class VehiculoTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNAS = {
        "N°", "Tipo", "Identificador", "Propietario", "Ingreso", "Salida",
        "Lavado", "Parqueo", "Valor lavado", "Total a pagar"
    };

    private List<Vehiculo> vehiculos = new ArrayList<>();

    public void setVehiculos(List<Vehiculo> vehiculos) {
        this.vehiculos = new ArrayList<>(vehiculos);
        fireTableDataChanged();
    }

    public Vehiculo getVehiculo(int fila) {
        return vehiculos.get(fila);
    }

    /** Fila donde está el registro con ese id, o -1. */
    public int buscarFila(int id) {
        for (int i = 0; i < vehiculos.size(); i++) {
            if (vehiculos.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return vehiculos.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Vehiculo v = vehiculos.get(fila);
        boolean dentro = v.estaDentro();
        Object[] valores = {
            v.getId(),
            v.getTipo().getNombre(),
            v.getIdentificador(),
            v.getPropietario(),
            Formato.fecha(v.getFechaIngreso()),
            dentro ? "(dentro)" : Formato.fecha(v.getFechaSalida()),
            v.getTipo().admiteLavado() ? (v.isLavadoSolicitado() ? "Sí" : "No") : "No aplica",
            dentro ? "Pendiente" : Formato.pesos(v.calcularParqueo()),
            Formato.pesos(v.calcularLavado()),
            dentro ? "Pendiente" : Formato.pesos(v.calcularTotal())
        };
        return valores[columna];
    }
}
