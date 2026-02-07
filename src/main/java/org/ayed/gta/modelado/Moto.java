package org.ayed.gta.modelado;

import org.ayed.gta.util.TipoVehiculo;

public class Moto extends Vehiculo {
    private static final int CANTIDAD_RUEDAS_MOTO = 2;
    private static final int COSTO_RUEDA_MOTO = 30;
    private static final int COSTO_QUINIENTOS_KM = 10;
    private static final int KM_POR_COSTO = 500;

    public Moto(String nombre, int precio, int capacidadGasolina, double kilometraje, double velocidadMaxima, String marca) {
        super(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca, TipoVehiculo.MOTO);
    }

    @Override
    public int obtenerCantidadRuedas() {
        return CANTIDAD_RUEDAS_MOTO;
    }

    @Override
    public int obtenerCostoMantenimiento() {
        return COSTO_RUEDA_MOTO * this.obtenerCantidadRuedas() + COSTO_LITRO * this.obtenerCapacidadGasolina() + (int)this.obtenerKilometraje() / KM_POR_COSTO * COSTO_QUINIENTOS_KM;
    }
}