package org.ayed.gta.util;

import org.ayed.tda.grafo.Heuristica;

public class HeuristicaManhattan implements Heuristica<Coordenada> {

    /**
     * Calcula el costo estimado (h) desde el origen hasta el destino.
     * Fórmula: |x1 - x2| + |y1 - y2|
     * * @param origen Coordenada actual.
     * @param destino Coordenada objetivo.
     * @return La distancia Manhattan entre los puntos.
     */
    @Override
    public int calcularPuntaje(Coordenada origen, Coordenada destino) {
        return Math.abs(origen.obtenerFila() - destino.obtenerFila()) + 
               Math.abs(origen.obtenerColumna() - destino.obtenerColumna());
    }
}