package org.ayed.algoritmos.dijkstra;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.grafo.Grafo;
import org.ayed.tda.lista.Lista;
import java.util.Map;

public class AlgoritmoDijkstra<T> {

    private class Candidato {
        T vertice;
        int distanciaAcumulada;

        public Candidato(T vertice, int distancia) {
            this.vertice = vertice;
            this.distanciaAcumulada = distancia;
        }
    }

    private class ComparadorDijkstra implements Comparador<Candidato> {
        @Override
        public int comparar(Candidato a, Candidato b) {
            // tiene mayor prioridad el de menor valor
            return Integer.compare(b.distanciaAcumulada, a.distanciaAcumulada);
        }
    }

    public Lista<T> encontrarCamino(Grafo<T> grafo, T origen, T destino) {
        if (grafo == null || origen == null || destino == null) {
            throw new IllegalArgumentException("Parametros nulos no permitidos");
        }
        //arbitrariamente seteo el diccionario en un tamanio de 100, si es chico se redimensionara
        Diccionario<T, Integer> distancias = new Diccionario<>(100);
        Diccionario<T, T> padres = new Diccionario<>(100);
        ColaPrioridad<Candidato> cola = new ColaPrioridad<>(new ComparadorDijkstra());

        cola.agregar(new Candidato(origen, 0));
        distancias.agregar(origen, 0);

        boolean destinoEncontrado = false;

        while (!cola.vacio() && !destinoEncontrado) {
            Candidato actual = cola.eliminar();
            T verticeActual = actual.vertice;

            // Verifico si es un nodo valido antes de procesar.

            Integer distanciaRegistrada = distancias.obtenerValor(verticeActual);
            boolean esCaminoValido = (distanciaRegistrada == null || actual.distanciaAcumulada <= distanciaRegistrada);

            if (esCaminoValido) {
                // Si es el destino, el while terminara en la proxima vuelta
                if (verticeActual.equals(destino)) {
                    destinoEncontrado = true;
                } else {
                    //si aun no es encontrado
                    Map<T, Integer> adyacentes = grafo.obtenerAdyacentes(verticeActual);

                    for (Map.Entry<T, Integer> entry : adyacentes.entrySet()) {
                        T vecino = entry.getKey();
                        int pesoArista = entry.getValue();

                        int nuevaDistancia = distanciaRegistrada + pesoArista;
                        Integer distanciaVecino = distancias.obtenerValor(vecino);

                        // Logica clave del algoritmo, encuentro la mejor distancia y actualizo
                        if (distanciaVecino == null || nuevaDistancia < distanciaVecino) {
                            distancias.agregar(vecino, nuevaDistancia);
                            padres.agregar(vecino, verticeActual);
                            cola.agregar(new Candidato(vecino, nuevaDistancia));
                        }
                    }
                }
            }
        }

        return reconstruirCamino(padres, origen, destino);
    }

    private Lista<T> reconstruirCamino(Diccionario<T, T> padres, T origen, T destino) {
        Lista<T> camino = new Lista<>();

        // Si no hay camino retornamos vacío.
        boolean hayCamino = (origen.equals(destino) || padres.obtenerValor(destino) != null);
        if (!hayCamino) {
            return camino;
        }

        T actual = destino;
        boolean continuar = true;

        while (actual != null && continuar) {
            camino.agregar(actual, 0);

            // si llego al origen entonces termino el ciclo
            if (actual.equals(origen)) {
                continuar = false; // termino y salgo del ciclo
            } else {
                // Si no llegamos aun continuo con la reconstruccion
                actual = padres.obtenerValor(actual);
            }
        }

        return camino;
    }
}