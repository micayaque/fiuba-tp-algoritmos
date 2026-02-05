package org.ayed.gta.util;

public enum Dificultad {

    FACIL(1000, 1000, 10, 3, 5),     
    MODERADA(500, 2500, 20, 5, 3),   
    DIFICIL(250, 7500, 50, 10, 1);   

    private final int tiempoLimite;
    private final int recompensaDinero;
    private final int recompensaCreditos;
    private final int cantidadCongestiones;
    private final int cantidadRecompensas;

    Dificultad(int tiempo, int dinero, int creditos, int congestiones, int recompensas) {
        this.tiempoLimite = tiempo;
        this.recompensaDinero = dinero;
        this.recompensaCreditos = creditos;
        this.cantidadCongestiones = congestiones;
        this.cantidadRecompensas = recompensas;
    }

    public int obtenerTiempoLimite() { 
        return this.tiempoLimite; 
    }

    public int obtenerRecompensaDinero() { 
        return this.recompensaDinero; 
    }
    
    public int obtenerRecompensaCreditos() { 
        return this.recompensaCreditos; 
    }
    
    public int obtenerCantidadCongestiones() { 
        return this.cantidadCongestiones; 
    }
    
    public int obtenerCantidadRecompensas() { 
        return this.cantidadRecompensas; 
    }
}