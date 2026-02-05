package org.ayed.gta.util;

import org.ayed.tda.grafo.Heuristica;

public class HeuristicaManhattan implements Heuristica<Coordenada> {

    @Override
    public int calcularPuntaje(Coordenada origen, Coordenada destino) {
        // Distancia Manhattan: |x1 - x2| + |y1 - y2|
        return Math.abs(origen.obtenerFila() - destino.obtenerFila()) + 
               Math.abs(origen.obtenerColumna() - destino.obtenerColumna());
    }
}