package org.ayed.tda.grafo;
import java.util.*;

import org.ayed.tda.lista.*;

public class Bfs<T> {

  /**
   * BFS que recorre TODO el grafo (aunque haya componentes desconectadas).
   * Devuelve una lista con las listas de componentes conectadas.
   */
  public Lista<Lista<T>> bfsCompleto(Grafo<T> grafo) {
      Lista<Lista<T>> componentes = new Lista<>();
      Lista<T> visitados = new Lista<>();

      for (T vertice : grafo.adyacencias.keySet()) {
          if (!visitados.contiene(vertice)) {
              componentes.agregar(bfsDesde(grafo, vertice, visitados));
          }
      }

      return componentes;
  }

  /**
   * BFS desde un vértice específico que pertenece a una componente.
   */
  private Lista<T> bfsDesde(Grafo<T> grafo, T inicio, Lista<T> visitados) {
      Cola<T> cola = new Cola<>();
      Lista<T> recorrido = new Lista<>();

      cola.agregar(inicio);
      visitados.agregar(inicio);

      while (!cola.vacio()) {

          T actual = cola.eliminar();
          recorrido.agregar(actual);

          for (T vecino : grafo.obtenerAdyacentes(actual).keySet()) {
              if (!visitados.contiene(vecino)) {
                  visitados.agregar(vecino);
                  cola.agregar(vecino);
              }
          }
      }

      return recorrido;
  }

  /**
   * BFS para encontrar el camino más corto entre dos vértices.
   * Si no existe camino, devuelve lista vacía.
   */
  public Lista<T> caminoMasCorto(Grafo<T> grafo, T inicio, T destino) {
      if (!grafo.adyacencias.containsKey(inicio) || !grafo.adyacencias.containsKey(destino)) {
          throw new ExcepcionGrafo("Algún vértice no existe en el grafo.");
      }

      Cola<T> cola = new Cola<>();
      Map<T, T> padre = new HashMap<>();
      Lista<T> visitados = new Lista<>();

      cola.agregar(inicio);
      visitados.agregar(inicio);
      padre.put(inicio, null);

      // BFS clásico hasta encontrar el destino
      T actual = null;
      while (!cola.vacio() && actual != destino) {
          actual = cola.eliminar();

          for (T vecino : grafo.obtenerAdyacentes(actual).keySet()) {
              if (!visitados.contiene(vecino)) {
                  visitados.agregar(vecino);
                  padre.put(vecino, actual);
                  cola.agregar(vecino);
              }
          }
      }
      Lista<T> resultado = new Lista<T>();

      if (actual == destino) {

        for (T v = destino; v != null; v = padre.get(v)) {
            resultado.agregar(v, 0);
        }
        }
        return resultado;
     
  }
}
