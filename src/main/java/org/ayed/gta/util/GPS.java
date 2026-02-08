package org.ayed.gta.util;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Heuristica;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;
import java.util.Map;

public class GPS {

    private GrafoMapa grafoMapa;
    private Mapa mapa;

    public GPS(Mapa mapa) {
        this.mapa = mapa;
        this.grafoMapa = new GrafoMapa(mapa);
    }

    public void actualizarGrafo() {
        this.grafoMapa.actualizar();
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

                Map<Coordenada, Integer> adyacentes = grafoMapa.obtenerGrafo().obtenerAdyacentes(actualCasillero);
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