package org.ayed.gta.modelado;

import org.ayed.gta.util.TipoVehiculo;

public class Moto extends Vehiculo {
    private static final int CANTIDAD_RUEDAS_MOTO = 2;
    private static final int COSTO_RUEDA_MOTO = 30;
    private static final int COSTO_QUINIENTOS_KM = 10;
    private static final int KM_POR_COSTO = 500;

    /**
     * Constructor de Moto.
     * Crea un vehículo de tipo MOTO con las características especificadas.
     *
     * @param nombre            El nombre del modelo.
     * @param precio            El valor de compra.
     * @param capacidadGasolina La capacidad del tanque en litros.
     * @param kilometraje       El kilometraje inicial.
     * @param velocidadMaxima   La velocidad máxima.
     * @param marca             La marca del fabricante.
     */
    public Moto(String nombre, int precio, int capacidadGasolina, double kilometraje, double velocidadMaxima, String marca) {
        super(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca, TipoVehiculo.MOTO);
    }

    /**
     * Obtiene la cantidad fija de ruedas para una moto.
     * @return Siempre devuelve CANTIDAD_RUEDAS_MOTO.
     */
    @Override
    public int obtenerCantidadRuedas() {
        return CANTIDAD_RUEDAS_MOTO;
    }

    /**
     * Calcula el costo diario de mantenimiento específico para motos.
     * Fórmula: (CostoRueda * 2) + (CostoLitro * Capacidad) + (CostoPorCada500Km).
     * @return El costo total de mantenimiento diario.
     */
    @Override
    public int obtenerCostoMantenimiento() {
        return COSTO_RUEDA_MOTO * this.obtenerCantidadRuedas() + COSTO_LITRO * this.obtenerCapacidadGasolina() + (int)this.obtenerKilometraje() / KM_POR_COSTO * COSTO_QUINIENTOS_KM;
    }
}