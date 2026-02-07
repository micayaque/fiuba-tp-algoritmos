package org.ayed.gta.util;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.Heuristica;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;
import java.util.Map;

public class GPS {

    private Grafo<Coordenada> grafo;
    private Mapa mapa;

    public GPS(Mapa mapa) {
        this.mapa = mapa;
        this.grafo = armarGrafo(mapa);
    }

    public void actualizarGrafo() {
        this.grafo = armarGrafo(this.mapa);
    }

    private static class ComparadorTuplaPrioridad implements Comparador<Tupla<Integer, Coordenada>> {
        @Override
        public int comparar(Tupla<Integer, Coordenada> a, Tupla<Integer, Coordenada> b) {
            return b.clave() - a.clave();
        }
    }

    public Lista<String> obtenerCamino(Coordenada origenActual) {
        Coordenada destino = new Coordenada(this.mapa.obtenerFilaDestino(), this.mapa.obtenerColDestino());
        Heuristica<Coordenada> heuristica = new HeuristicaManhattan();

        ColaPrioridad<Tupla<Integer, Coordenada>> noVisitados = new ColaPrioridad<>(new ComparadorTuplaPrioridad());
        
        int tamEstimado = mapa.obtenerFilas() * mapa.obtenerColumnas();
        
        Conjunto<Coordenada> visitados = new Conjunto<>(tamEstimado);

        Diccionario<Coordenada, Coordenada> padres = new Diccionario<>(tamEstimado);
        Diccionario<Coordenada, Integer> distancias = new Diccionario<>(tamEstimado);

        distancias.agregar(origenActual, 0);
        int hInicial = heuristica.calcularPuntaje(origenActual, destino);
        noVisitados.agregar(new Tupla<>(hInicial, origenActual));

        while (!noVisitados.vacio()) {
            Tupla<Integer, Coordenada> actualTupla = noVisitados.eliminar();
            Coordenada actualCasillero = actualTupla.valor();

            if (!visitados.contiene(actualCasillero)) {
                visitados.agregar(actualCasillero);

                if (actualCasillero.equals(destino)) {
                    Lista<String> pasos = new Lista<>();
                    reconstruirCaminoRecursivo(padres, actualCasillero, pasos);
                    return pasos;
                }

                Map<Coordenada, Integer> adyacentes = grafo.obtenerAdyacentes(actualCasillero);
                for (Coordenada vecino : adyacentes.keySet()) {
                    int costoMovimiento = adyacentes.get(vecino); 

                    Integer costoAcumulado = distancias.obtenerValor(actualCasillero); 
                    int costoAcumuladoActual = (costoAcumulado == null) ? 0 : costoAcumulado;

                    int nuevoCostoHaciaVecino = costoAcumuladoActual + costoMovimiento;
                    
                    Integer costoConocidoVecino = distancias.obtenerValor(vecino); 
                    int mejorCostoVecino = (costoConocidoVecino == null) ? Integer.MAX_VALUE : costoConocidoVecino;

                    if (nuevoCostoHaciaVecino < mejorCostoVecino) { 
                        padres.agregar(vecino, actualCasillero);
                        distancias.agregar(vecino, nuevoCostoHaciaVecino);
                        
                        int distanciaEstimadaAlDestino = heuristica.calcularPuntaje(vecino, destino);
                        int prioridad = nuevoCostoHaciaVecino + distanciaEstimadaAlDestino;
                        noVisitados.agregar(new Tupla<>(prioridad, vecino));
                    }
                }
            }
        }
        return new Lista<>();
    }
    
    private Grafo<Coordenada> armarGrafo(Mapa mapa) {
        Grafo<Coordenada> grafo = new Grafo<>();
        int totalFilas = mapa.obtenerFilas();
        int totalColumnas = mapa.obtenerColumnas();

        for (int fila = 0; fila < totalFilas; fila++) {
            for (int columna = 0; columna < totalColumnas; columna++) {
                if (mapa.obtenerCasillero(fila, columna) != TipoCasillero.EDIFICIO) grafo.agregarVertice(new Coordenada(fila, columna));
            }
        }

        int[][] desplazamientosPosibles = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int filaActual = 0; filaActual < totalFilas; filaActual++) {
            for (int columnaActual = 0; columnaActual < totalColumnas; columnaActual++) {
                
                if (mapa.obtenerCasillero(filaActual, columnaActual) != TipoCasillero.EDIFICIO) {
                    
                    Coordenada coordenadaOrigen = new Coordenada(filaActual, columnaActual);
                    
                    for (int[] desplazamiento : desplazamientosPosibles) {
                        int filaVecino = filaActual + desplazamiento[0];
                        int columnaVecino = columnaActual + desplazamiento[1];

                        boolean estaDentroDelMapa = filaVecino >= 0 && filaVecino < totalFilas && 
                                                    columnaVecino >= 0 && columnaVecino < totalColumnas;
                        
                        if (estaDentroDelMapa) {
                            TipoCasillero tipoTerrenoVecino = mapa.obtenerCasillero(filaVecino, columnaVecino);
                            if (tipoTerrenoVecino != TipoCasillero.EDIFICIO) {
                                int costoMovimiento = (tipoTerrenoVecino == TipoCasillero.CONGESTION) ? 5 : 1;
                                Coordenada coordenadaDestino = new Coordenada(filaVecino, columnaVecino);
                                grafo.agregarArista(coordenadaOrigen, coordenadaDestino, costoMovimiento);
                            }
                        }
                    }
                }
            }
        }
        return grafo;
    }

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