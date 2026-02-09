package org.ayed.gta.util;

import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.vector.Vector;

public class GrafoMapa {
    private Grafo<Coordenada> grafo;
    private Vector<Coordenada> vertices;
    private Coordenada origen;
    private Coordenada destino;
    private final Mapa mapa;

    public GrafoMapa(Mapa mapa) {
        this.mapa = mapa;
        reconstruirDesdeMapa();
    }

    public void actualizar() {
        if (this.mapa != null) {
            reconstruirDesdeMapa();
        }
    }

    private void reconstruirDesdeMapa() {
        this.vertices = new Vector<>();
        this.grafo = construirGrafo(this.mapa, this.vertices);
        this.origen = new Coordenada(this.mapa.obtenerFilaInicio(), this.mapa.obtenerColInicio());
        this.destino = new Coordenada(this.mapa.obtenerFilaDestino(), this.mapa.obtenerColDestino());
    }


    public Grafo<Coordenada> obtenerGrafo() {
        return this.grafo;
    }

    public Vector<Coordenada> obtenerVertices() {
        return this.vertices;
    }

    public Coordenada obtenerOrigen() {
        return this.origen;
    }

    public Coordenada obtenerDestino() {
        return this.destino;
    }


    private Grafo<Coordenada> construirGrafo(Mapa mapa, Vector<Coordenada> vertices) {
        Grafo<Coordenada> nuevoGrafo = new Grafo<>();
        int totalFilas = mapa.obtenerFilas();
        int totalColumnas = mapa.obtenerColumnas();

        for (int fila = 0; fila < totalFilas; fila++) {
            for (int columna = 0; columna < totalColumnas; columna++) {
                if (mapa.obtenerCasillero(fila, columna) != TipoCasillero.EDIFICIO) {
                    Coordenada coord = new Coordenada(fila, columna);
                    nuevoGrafo.agregarVertice(coord);
                    vertices.agregar(coord);
                }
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

                        boolean estaDentroDelMapa = filaVecino >= 0 && filaVecino < totalFilas && columnaVecino >= 0 && columnaVecino < totalColumnas;

                        if (estaDentroDelMapa) {
                            TipoCasillero tipoTerrenoVecino = mapa.obtenerCasillero(filaVecino, columnaVecino);
                            if (tipoTerrenoVecino != TipoCasillero.EDIFICIO) {
                                int costoMovimiento = (tipoTerrenoVecino == TipoCasillero.CONGESTION) ? 5 : 1;
                                Coordenada coordenadaDestino = new Coordenada(filaVecino, columnaVecino);
                                nuevoGrafo.agregarArista(coordenadaOrigen, coordenadaDestino, costoMovimiento);
                            }
                        }
                    }
                }
            }
        }
        return nuevoGrafo;
    }
}