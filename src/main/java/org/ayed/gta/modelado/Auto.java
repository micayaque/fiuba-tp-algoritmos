package org.ayed.gta.modelado;

import org.ayed.gta.util.TipoVehiculo;

public class Auto extends Vehiculo {
    private static final int CANTIDAD_RUEDAS_AUTO = 4;
    private static final int COSTO_RUEDA_AUTO = 50;
    private static final int COSTO_MIL_KM = 10;
    private static final int KM_POR_COSTO = 1000;

    /**
     * Constructor de Auto.
     * Pre: Los parámetros no son nulos y los valores numéricos son >= 0.
     * Post: Se crea una nueva instancia de Auto con los datos provistos.
     *
     * @param nombre            El nombre del vehículo.
     * @param precio            El valor del vehículo.
     * @param capacidadGasolina La capacidad del tanque de gasolina en litros.
     * @param kilometraje      El kilometraje del vehículo.
     * @param velocidadMaxima   La velocidad máxima del vehículo.
     */
    public Auto(String nombre, int precio, int capacidadGasolina, double kilometraje, double velocidadMaxima, String marca) {
        super(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca, TipoVehiculo.AUTO);
    }

    /**
     * Obtiene la cantidad de ruedas del vehículo.
     * Pre: El vehículo fue inicializado.
     * Post: Devuelve 4 si es AUTO.
     * @return La cantidad de ruedas del vehículo.
     */
    @Override
    public int obtenerCantidadRuedas() {
        return CANTIDAD_RUEDAS_AUTO;
    }

    /**
     * Calcula y obtiene el costo diario de mantenimiento del vehículo.
     * costoPorRueda * cantidadRuedas) + (costoPorLitro * capacidadGasolina).
     * Pre: El vehículo fue inicializado.
     * Post: Se devuelve el costo total de mantenimiento.
     * @return El costo de mantenimiento del vehículo.
     */
    @Override
    public int obtenerCostoMantenimiento() {
        return COSTO_RUEDA_AUTO * this.obtenerCantidadRuedas() + COSTO_LITRO * this.obtenerCapacidadGasolina() + (int)this.obtenerKilometraje() / KM_POR_COSTO * COSTO_MIL_KM;
    }
}