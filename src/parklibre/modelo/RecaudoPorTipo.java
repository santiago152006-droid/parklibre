package parklibre.modelo;

/**
 * Resultado de la consulta "total recaudado por tipo de vehículo en un día".
 *
 * @author Santiago Rodriguez
 */
public class RecaudoPorTipo {

    private final TipoVehiculo tipo;
    private int cantidad;
    private long totalParqueo;
    private long totalLavado;

    public RecaudoPorTipo(TipoVehiculo tipo) {
        this.tipo = tipo;
    }

    /** Suma el cobro de un vehículo que salió ese día. */
    public void agregar(Vehiculo vehiculo) {
        cantidad++;
        totalParqueo += vehiculo.calcularParqueo();
        totalLavado += vehiculo.calcularLavado();
    }

    public TipoVehiculo getTipo() {
        return tipo;
    }

    public int getCantidad() {
        return cantidad;
    }

    public long getTotalParqueo() {
        return totalParqueo;
    }

    public long getTotalLavado() {
        return totalLavado;
    }

    public long getTotal() {
        return totalParqueo + totalLavado;
    }
}
