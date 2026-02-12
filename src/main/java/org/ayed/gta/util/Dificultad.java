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

    /**
     * Constructor privado del Enum.
     * @param tiempo Tiempo límite en segundos.
     * @param dinero Dinero otorgado al ganar.
     * @param creditos Créditos de garaje otorgados al ganar.
     * @param congestiones Cantidad de obstáculos a generar.
     * @param recompensas Cantidad de items de ayuda a generar.
     */
    Dificultad(int tiempo, int dinero, int creditos, int congestiones, int recompensas) {
        this.tiempoLimite = tiempo;
        this.recompensaDinero = dinero;
        this.recompensaCreditos = creditos;
        this.cantidadCongestiones = congestiones;
        this.cantidadRecompensas = recompensas;
    }

    /**
     * Obtiene el tiempo límite para completar la misión.
     * @return Tiempo límite.
     */
    public int obtenerTiempoLimite() { 
        return this.tiempoLimite; 
    }

    /**
     * Obtiene la recompensa monetaria por victoria.
     * @return Monto de dinero.
     */
    public int obtenerRecompensaDinero() { 
        return this.recompensaDinero; 
    }
    
    /**
     * Obtiene la recompensa en créditos de garaje por victoria.
     * @return Cantidad de créditos.
     */
    public int obtenerRecompensaCreditos() { 
        return this.recompensaCreditos; 
    }
    
    /**
     * Obtiene la cantidad de obstáculos (congestiones) a generar en el mapa.
     * @return Cantidad de congestiones.
     */
    public int obtenerCantidadCongestiones() { 
        return this.cantidadCongestiones; 
    }
    
    /**
     * Obtiene la cantidad de items de recompensa a generar en el mapa.
     * @return Cantidad de recompensas.
     */
    public int obtenerCantidadRecompensas() { 
        return this.cantidadRecompensas; 
    }
}