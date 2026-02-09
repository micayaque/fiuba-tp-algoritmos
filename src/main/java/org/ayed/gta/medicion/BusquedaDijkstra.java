package org.ayed.gta.medicion;

import java.util.Map;

import org.ayed.gta.util.Coordenada;
import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.tupla.Tupla;

public class BusquedaDijkstra {
    private static class ComparadorTuplaPrioridad implements Comparador<Tupla<Integer, Coordenada>> {
        @Override
        public int comparar(Tupla<Integer, Coordenada> a, Tupla<Integer, Coordenada> b) {
            return b.clave() - a.clave();
        }
    }

    public ResultadoBusqueda dijkstra(Grafo<Coordenada> grafo, Coordenada origen, Coordenada destino, int capacidad) {
        long tiempoInicio = System.nanoTime();
        int verticesProcesados = 0;
        int relajaciones = 0;
        boolean encontrado = false;

        Conjunto<Coordenada> visitados = new Conjunto<>(capacidad);
        Diccionario<Coordenada, Integer> distancias = new Diccionario<>(capacidad);
        ColaPrioridad<Tupla<Integer, Coordenada>> frontera = new ColaPrioridad<>(new ComparadorTuplaPrioridad());

        distancias.agregar(origen, 0);
        frontera.agregar(new Tupla<>(0, origen));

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
                            frontera.agregar(new Tupla<>(nuevoCosto, vecino));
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
