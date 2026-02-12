package org.ayed.gta.util;

import java.util.Objects;

public class Coordenada {
    private int fila;
    private int columna;

    /**
     * Constructor de Coordenada.
     * @param fila La posición vertical (índice de fila).
     * @param columna La posición horizontal (índice de columna).
     */
    public Coordenada(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    /**
     * Obtiene el índice de la fila.
     * @return El número de fila.
     */
    public int obtenerFila() {
        return fila; 
    }

    /**
     * Obtiene el índice de la columna.
     * @return El número de columna.
     */
    public int obtenerColumna() {
        return columna; 
    }

    /**
     * Compara si dos coordenadas son iguales basándose en sus valores de fila y columna.
     * @param obj El objeto con el que se compara.
     * @return true si ambos objetos son coordenadas y tienen los mismos valores.
     */
    @Override
    public boolean equals(Object obj) {
        boolean sonIguales = false;
        if (this == obj) {
            sonIguales = true;
        } else if (obj != null && getClass() == obj.getClass()) {
            Coordenada c = (Coordenada) obj;
            sonIguales = (this.fila == c.fila && this.columna == c.columna);
        }
        return sonIguales;
    }

    /**
     * Genera un código hash único basado en la fila y la columna.
     * Necesario para usar Coordenada como clave en HashMaps o HashSets.
     * @return El código hash entero.
     */
    @Override
    public int hashCode() {
        return Math.abs(Objects.hash(fila, columna));
    }
}