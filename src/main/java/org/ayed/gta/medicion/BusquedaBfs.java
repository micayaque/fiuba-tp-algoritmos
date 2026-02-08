package org.ayed.gta.medicion;

import org.ayed.gta.util.Coordenada;
import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.lista.Cola;

public class BusquedaBfs {

    public ResultadoBusqueda bfs(Grafo<Coordenada> grafo, Coordenada origen, Coordenada destino, int capacidad) {
        long tiempoInicio = System.nanoTime();
        int verticesProcesados = 0;
        int vecinosExplorados = 0;
        boolean encontrado = false;

        Conjunto<Coordenada> visitados = new Conjunto<>(capacidad);
        Diccionario<Coordenada, Integer> distancias = new Diccionario<>(capacidad);
        Cola<Coordenada> cola = new Cola<>();

        visitados.agregar(origen);
        distancias.agregar(origen, 0);
        cola.agregar(origen);

        while (!cola.vacio() && !encontrado) {
            Coordenada actual = cola.eliminar();
            verticesProcesados++;

            if (actual.equals(destino)) encontrado = true;
            if (!encontrado) {
                for (Coordenada vecino : grafo.obtenerAdyacentes(actual).keySet()) {
                    vecinosExplorados++;
                    if (!visitados.contiene(vecino)) {
                        visitados.agregar(vecino);
                        distancias.agregar(vecino, distancias.obtenerValor(actual) + 1);
                        cola.agregar(vecino);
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
        return new ResultadoBusqueda(encontrado, distanciaFinal, tiempoNs, verticesProcesados, vecinosExplorados);
    }
}
