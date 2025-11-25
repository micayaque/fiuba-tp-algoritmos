package org.ayed.gta;

import java.util.Random;

public class Mision {
    private Mapa mapa;
    private Dificultad dificultad;
    private TipoVehiculo vehiculoRequerido;

    public Mision(Dificultad dificultad, String rutaMapa) {
        this.dificultad = dificultad;
        this.vehiculoRequerido = null;
        
        this.mapa = new Mapa(rutaMapa);

        this.mapa.agregarItemsAleatorios(dificultad.obtenerCantidadCongestiones(), TipoCasillero.CONGESTION);
        this.mapa.agregarItemsAleatorios(dificultad.obtenerCantidadRecompensas(), TipoCasillero.RECOMPENSA);

        this.asignarVehiculoRequerido();
    }

    private void asignarVehiculoRequerido() {
        if (this.dificultad == Dificultad.DIFICIL) {
            Random random = new Random();
            int sorteo = random.nextInt(3);
            switch (sorteo) {
                case 0: 
                    this.vehiculoRequerido = TipoVehiculo.AUTO;
                    break;
                case 1: 
                    this.vehiculoRequerido = TipoVehiculo.MOTO;
                    break;
                case 2: 
                    this.vehiculoRequerido = TipoVehiculo.EXOTICO;
                    break;
            }
        }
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