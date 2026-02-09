package org.ayed.gta.medicion;

import java.util.Map;

import org.ayed.gta.util.Coordenada;
import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.grafo.Heuristica;
import org.ayed.tda.tupla.Tupla;

public class BusquedaAEstrella {
    private static class ComparadorTuplaPrioridad implements Comparador<Tupla<Integer, Coordenada>> {
        @Override
        public int comparar(Tupla<Integer, Coordenada> a, Tupla<Integer, Coordenada> b) {
            return b.clave() - a.clave();
        }
    }

    public ResultadoBusqueda aEstrella(Grafo<Coordenada> grafo, Coordenada origen, Coordenada destino, int capacidad, Heuristica<Coordenada> heuristica) {
        Diccionario<Coordenada, Coordenada> padres = new Diccionario<>(capacidad);
        return aEstrella(grafo, origen, destino, capacidad, heuristica, padres);
    }

    public Diccionario<Coordenada, Coordenada> aEstrellaConPadres(Grafo<Coordenada> grafo, Coordenada origen, Coordenada destino, int capacidad, Heuristica<Coordenada> heuristica) {
        Diccionario<Coordenada, Coordenada> padres = new Diccionario<>(capacidad);
        aEstrella(grafo, origen, destino, capacidad, heuristica, padres);
        return padres;
    }

    private ResultadoBusqueda aEstrella(Grafo<Coordenada> grafo, Coordenada origen, Coordenada destino, int capacidad, Heuristica<Coordenada> heuristica, Diccionario<Coordenada, Coordenada> padres) {
        long tiempoInicio = System.nanoTime();
        int verticesProcesados = 0;
        int relajaciones = 0;
        boolean encontrado = false;

        Conjunto<Coordenada> visitados = new Conjunto<>(capacidad);
        Diccionario<Coordenada, Integer> distancias = new Diccionario<>(capacidad);
        ColaPrioridad<Tupla<Integer, Coordenada>> frontera = new ColaPrioridad<>(new ComparadorTuplaPrioridad());

        distancias.agregar(origen, 0);
        int hInicial = heuristica.calcularPuntaje(origen, destino);
        frontera.agregar(new Tupla<>(hInicial, origen));

        while (!frontera.vacio() && !encontrado) {
            Coordenada actual = frontera.eliminar().valor();
            if (!visitados.contiene(actual)) {
                visitados.agregar(actual);
                verticesProcesados++;

                if (actual.equals(destino)) encontrado = true;
                else {
                    Map<Coordenada, Integer> adyacentes = grafo.obtenerAdyacentes(actual);
                    for (Coordenada vecino : adyacentes.keySet()) {
                        relajaciones++;
                        int pesoArista = adyacentes.get(vecino);
                        Integer costoAcumulado = distancias.obtenerValor(actual);
                        int nuevoCosto = costoAcumulado + pesoArista;
                        Integer costoConocido = distancias.obtenerValor(vecino);
                        int mejorCosto = (costoConocido == null) ? Integer.MAX_VALUE : costoConocido;
                        if (nuevoCosto < mejorCosto) {
                            distancias.agregar(vecino, nuevoCosto);
                            if (padres != null) padres.agregar(vecino, actual);
                            int prioridadEstimada = heuristica.calcularPuntaje(vecino, destino);
                            frontera.agregar(new Tupla<>(nuevoCosto + prioridadEstimada, vecino));
                        }
                    }
                }
            }
        }

        int distanciaFinal = -1;
        if (encontrado) {
            Integer d = distancias.obtenerValor(destino);
            distanciaFinal = d == null ? -1 : d;
        }

        long tiempoNs = System.nanoTime() - tiempoInicio;
        return new ResultadoBusqueda(encontrado, distanciaFinal, tiempoNs, verticesProcesados, relajaciones);
    }
}
