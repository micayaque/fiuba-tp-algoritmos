package org.ayed.gta.util;

import org.ayed.gta.medicion.BusquedaAEstrella;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Heuristica;
import org.ayed.tda.lista.Lista;

public class GPS {

    private GrafoMapa grafoMapa;
    private Mapa mapa;

    /**
     * Constructor del GPS.
     * @param mapa El mapa sobre el cual se calcularán las rutas.
     */
    public GPS(Mapa mapa) {
        this.mapa = mapa;
        this.grafoMapa = new GrafoMapa(mapa);
    }

    /**
     * Calcula el camino óptimo desde una posición hasta el destino del mapa.
     * @param origenActual Coordenada actual del jugador.
     * @return Lista de Strings con los pasos ("ARRIBA", "ABAJO", etc.).
     */
    public Lista<String> obtenerCamino(Coordenada origenActual) {
        Lista<String> pasos = new Lista<>();
        Coordenada destino = new Coordenada(this.mapa.obtenerFilaDestino(), this.mapa.obtenerColDestino());
        Heuristica<Coordenada> heuristica = new HeuristicaManhattan();
        if (!origenActual.equals(destino)) {
            int tamEstimado = mapa.obtenerFilas() * mapa.obtenerColumnas();
            BusquedaAEstrella buscador = new BusquedaAEstrella();
            Diccionario<Coordenada, Coordenada> padres = buscador.aEstrellaConPadres(grafoMapa.obtenerGrafo(), origenActual, destino, tamEstimado, heuristica);
            if (padres.obtenerValor(destino) != null) reconstruirCaminoRecursivo(padres, destino, pasos);
        }
        return pasos;
    }
    
    /**
     * Reconstruye el camino desde el destino hacia atrás usando el diccionario de padres, y luego genera las instrucciones de movimiento.
     */
    private void reconstruirCaminoRecursivo(Diccionario<Coordenada, Coordenada> padres, Coordenada actual, Lista<String> pasos) {
        Coordenada anterior = padres.obtenerValor(actual);
        if (anterior != null) {
            reconstruirCaminoRecursivo(padres, anterior, pasos);
            if (actual.obtenerFila() < anterior.obtenerFila()) pasos.agregar("ARRIBA");
            else if (actual.obtenerFila() > anterior.obtenerFila()) pasos.agregar("ABAJO");
            else if (actual.obtenerColumna() < anterior.obtenerColumna()) pasos.agregar("IZQUIERDA");
            else if (actual.obtenerColumna() > anterior.obtenerColumna()) pasos.agregar("DERECHA");
        }
    }
}