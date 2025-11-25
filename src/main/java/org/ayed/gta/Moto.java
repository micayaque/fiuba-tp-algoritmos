package org.ayed.gta;

public class Moto extends Vehiculo {
    private static final int CANTIDAD_RUEDAS_MOTO = 2;
    private static final int COSTO_RUEDA_MOTO = 30;
    private static final int COSTO_QUINIENTOS_KM = 10;
    private static final int KM_POR_COSTO = 500;

    public Moto(String nombre, int precio, int capacidadGasolina, double kilometraje, double velocidadMaxima, String marca) {
        super(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca, TipoVehiculo.MOTO);
    }

    @Override
    public int getCantidadRuedas() {
        return CANTIDAD_RUEDAS_MOTO;
    }

    @Override
    public int obtenerCostoMantenimiento() {
        return COSTO_RUEDA_MOTO * this.getCantidadRuedas() + COSTO_LITRO * this.getCapacidadGasolina() + (int)this.getKilometraje() / KM_POR_COSTO * COSTO_QUINIENTOS_KM;
    }
}