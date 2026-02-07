package org.ayed.gta.util;

import java.util.Objects;

public class Coordenada {
    private int fila;
    private int columna;

    public Coordenada(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int obtenerFila() {
        return fila; 
    }
    public int obtenerColumna() {
        return columna; 
    }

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

    @Override
    public int hashCode() {
        return Math.abs(Objects.hash(fila, columna));
    }
}