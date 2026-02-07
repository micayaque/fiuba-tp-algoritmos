package org.ayed.gta.modelado;

import java.util.Random;

import org.ayed.gta.util.Dificultad;
import org.ayed.gta.util.Mapa;
import org.ayed.gta.util.TipoCasillero;
import org.ayed.gta.util.TipoVehiculo;

public class Mision {
    private Mapa mapa;
    private Dificultad dificultad;
    private TipoVehiculo vehiculoRequerido;

    public Mision(Dificultad dificultad, String rutaMapa) {
        this.dificultad = dificultad;
        this.vehiculoRequerido = asignarVehiculoRequerido();
        this.mapa = new Mapa(rutaMapa);
        this.mapa.agregarItemsAleatorios(dificultad.obtenerCantidadCongestiones(), TipoCasillero.CONGESTION);
        this.mapa.agregarItemsAleatorios(dificultad.obtenerCantidadRecompensas(), TipoCasillero.RECOMPENSA);
    }

    private TipoVehiculo asignarVehiculoRequerido() {
        Random random = new Random();
        int sorteo = random.nextInt(3);
        TipoVehiculo vehiculo = null;
        switch (sorteo) {
            case 0: 
                vehiculo = TipoVehiculo.AUTO;
                break;
            case 1: 
                vehiculo = TipoVehiculo.MOTO;
                break;
            case 2: 
                vehiculo = TipoVehiculo.EXOTICO;
                break;
        }
        return vehiculo;
    }

    public Mapa obtenerMapa() {
        return this.mapa;
    }

    public Dificultad obtenerDificultad() {
        return this.dificultad;
    }

    public TipoVehiculo obtenerVehiculoRequerido() {
        return this.vehiculoRequerido;
    }
}