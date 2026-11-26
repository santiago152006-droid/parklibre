package parklibre.modelo;

/**
 * Interface de los vehículos que pueden pedir servicio de lavado.
 * La implementan solamente Carro ($15.000) y Moto ($8.000). La Bicicleta NO.
 *
 * @author Santiago Rodriguez
 */
public interface Lavable {

    /** Valor del servicio de lavado en pesos. */
    long getValorLavado();
}
