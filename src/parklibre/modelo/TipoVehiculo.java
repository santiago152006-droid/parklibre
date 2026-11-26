package parklibre.modelo;

/**
 * Tipos de vehículo que recibe el parqueadero.
 * La ventana usa esta información para llenar el selector de tipo y para habilitar
 * el campo de lavado solo en los tipos que implementan {@link Lavable}.
 *
 * @author Santiago Rodriguez
 */
public enum TipoVehiculo {

    CARRO("Carro", "ABC123", true),
    MOTO("Moto", "XYZ12D", true),
    BICICLETA("Bicicleta", "BIC-0042", false);

    private final String nombre;
    private final String ejemploIdentificador;
    private final boolean admiteLavado;

    TipoVehiculo(String nombre, String ejemploIdentificador, boolean admiteLavado) {
        this.nombre = nombre;
        this.ejemploIdentificador = ejemploIdentificador;
        this.admiteLavado = admiteLavado;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEjemploIdentificador() {
        return ejemploIdentificador;
    }

    /** true para Carro y Moto (implementan Lavable); false para Bicicleta. */
    public boolean admiteLavado() {
        return admiteLavado;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
