package org.ayed.gta.modelado;

import org.ayed.gta.util.TipoVehiculo;

public class Exotico extends Vehiculo {
    private int cantidadRuedas;
    private static final int COSTO_BASE_RUEDA_EXOTICO = 10;
    private static final int COSTO_FIJO_KM_EXOTICO = 100;
    
    /**
     * Constructor de Exotico.
     * Crea un vehículo de tipo EXOTICO con características personalizadas.
     *
     * @param nombre            El nombre del vehículo.
     * @param precio            El valor del vehículo.
     * @param capacidadGasolina La capacidad del tanque de gasolina en litros.
     * @param kilometraje       El kilometraje inicial.
     * @param velocidadMaxima   La velocidad máxima del vehículo.
     * @param cantidadRuedas    La cantidad de ruedas (variable en exóticos).
     * @param marca             La marca del fabricante.
     */
    public Exotico(String nombre, int precio, int capacidadGasolina, double kilometraje, double velocidadMaxima, int cantidadRuedas, String marca) {
        super(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca, TipoVehiculo.EXOTICO);
        this.cantidadRuedas = cantidadRuedas;
    }    

    /**
     * Calcula el costo de mantenimiento asociado a las ruedas.
     * Utiliza la fórmula de la suma de Gauss (n * (n + 1) / 2) multiplicada por el costo base.
     * * @return El costo total relacionado con las ruedas.
     */
    public int costoPorRueda() {
        int n = this.cantidadRuedas;
        return n * (n + 1) / 2 * COSTO_BASE_RUEDA_EXOTICO;
    }

    /**
     * Obtiene la cantidad de ruedas del vehículo exótico.
     * @return La cantidad de ruedas configurada.
     */
    @Override
    public int obtenerCantidadRuedas() {
        return this.cantidadRuedas;
    }

    /**
     * Calcula el costo diario de mantenimiento específico para vehículos exóticos.
     * Fórmula: CostoRuedas(Gauss) + (CostoLitro * Capacidad) + CostoFijoKm.
     * * @return El costo total de mantenimiento diario.
     */
    @Override
    public int obtenerCostoMantenimiento() {
        return this.costoPorRueda() + COSTO_LITRO * this.obtenerCapacidadGasolina() + COSTO_FIJO_KM_EXOTICO;
    }
}