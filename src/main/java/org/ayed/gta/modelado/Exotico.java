package org.ayed.gta.modelado;

import org.ayed.gta.util.TipoVehiculo;

public class Exotico extends Vehiculo {
    private int cantidadRuedas;
    private static final int COSTO_BASE_RUEDA_EXOTICO = 10;
    private static final int COSTO_FIJO_KM_EXOTICO = 100;
    
    public Exotico(String nombre, int precio, int capacidadGasolina, double kilometraje, double velocidadMaxima, int cantidadRuedas, String marca) {
        super(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca, TipoVehiculo.EXOTICO);
        this.cantidadRuedas = cantidadRuedas;
    }    

    public int costoPorRueda() {
        int n = this.cantidadRuedas;
        return n * (n + 1) / 2 * COSTO_BASE_RUEDA_EXOTICO; //uso la suma de gauss
    }

    @Override
    public int obtenerCantidadRuedas() {
        return this.cantidadRuedas;
    }

    @Override
    public int obtenerCostoMantenimiento() {
        return this.costoPorRueda() + COSTO_LITRO * this.obtenerCapacidadGasolina() + COSTO_FIJO_KM_EXOTICO;
    }
}