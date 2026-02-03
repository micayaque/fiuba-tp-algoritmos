package org.ayed.tda.lista;

import org.ayed.tda.iterador.ExcepcionNoHayDato;
import org.ayed.tda.iterador.Iterador;

public class Lista<T> {
    Nodo<T> primero;
    Nodo<T> ultimo;
    int cantidadDatos;

    /**
     * Constructor de Lista.
     */
    public Lista() {
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Lista.
     *
     * @param lista Lista a copiar.
     *              No puede ser nula.
     * @throws ExcepcionLista si la lista es nula.
     */
    public Lista(Lista<T> lista) {
        if (lista == null) throw new ExcepcionLista("La lista a copiar no puede ser nula.");
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;
        Nodo<T> actual = lista.primero;
        while (actual != null) {
            this.agregar(actual.dato);
            actual = actual.siguiente;
        }
    }

    /**
     * Agrega un dato al final de la lista.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nuevoNodo = new Nodo<>(dato);
        if (this.vacio()) {
            this.primero = nuevoNodo;
            this.ultimo = nuevoNodo;
        } else {
            this.ultimo.siguiente = nuevoNodo;
            nuevoNodo.anterior = this.ultimo;
            this.ultimo = nuevoNodo;
        }
        this.cantidadDatos++;
    }

    /**
     * Agrega un dato a la lista en el índice indicado.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * agregar(4, 1);
     * >> 0 -> 4 -> 1 -> 5 -> 3
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void agregar(T dato, int indice) {
        if (indice < 0 || indice > this.cantidadDatos) throw new ExcepcionLista("Indice inválido");
        if(indice == this.cantidadDatos) agregar(dato);
        else if(indice == 0) agregarAlPrincipio(dato);
        else agregarEnElMedio(dato, indice);
    }

    private void agregarAlPrincipio(T dato) {
        Nodo<T> nuevoNodo = new Nodo<>(dato, null, this.primero);
        if (this.primero != null) this.primero.anterior = nuevoNodo;
        else this.ultimo = nuevoNodo;
        this.primero = nuevoNodo;
        this.cantidadDatos++;
    }

    private void agregarEnElMedio(T dato, int indice) {
        Nodo<T> actual = obtenerNodoEnIndice(indice);
        Nodo<T> nuevoNodo = new Nodo<>(dato, actual.anterior, actual);
        actual.anterior.siguiente = nuevoNodo;
        actual.anterior = nuevoNodo;
        this.cantidadDatos++;
    }

     Nodo<T> obtenerNodoEnIndice(int indice) {
        Nodo<T> actual;
        if (indice < this.cantidadDatos/2) {
            actual = this.primero;
            for(int i= 0; i < indice; i++) actual = actual.siguiente;
        } else {
            actual = ultimo;
            for (int i = cantidadDatos - 1; i > indice; i--) actual = actual.anterior;
        }
        return actual;
    }

    /**
     * Elimina el último dato de la lista
     *
     * @return el dato eliminado.
     * @throws ExcepcionLista si la lista está vacía.
     */
    public T eliminar() {
        if(this.vacio()) throw new ExcepcionLista("Lista vacia");
        T datoEliminado = this.ultimo.dato;
        if (cantidadDatos ==1 ){
            this.primero = null;
            this.ultimo = null;
        } else {
            this.ultimo = this.ultimo.anterior;
            this.ultimo.siguiente = null;
        }
        cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Elimina el dato de la lista en el índice indicado por parámetro.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * eliminar(1);
     * >> 0 -> 5 -> 3
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato eliminado.
     */
    public T eliminar(int indice) {
        if (indice <0 || indice >= this.cantidadDatos) throw new ExcepcionLista("Indice inválido");
        T datoEliminado = null;
        if(indice == 0) datoEliminado = eliminarPrimero();
        else if(indice == this.cantidadDatos -1) datoEliminado = eliminar();
        else datoEliminado = eliminarEnElMedio(indice);
        return datoEliminado;
    }

    private T eliminarPrimero() {
        T datoEliminado = primero.dato;
        this.primero = this.primero.siguiente;
        if(this.primero != null) this.primero.anterior = null;
        else this.ultimo = null;
        this.cantidadDatos--;
        return datoEliminado;
    }

    private T eliminarEnElMedio(int indice) {
        Nodo<T> nodoAEliminar = obtenerNodoEnIndice(indice);
        T datoEliminado = nodoAEliminar.dato;
        nodoAEliminar.anterior.siguiente = nodoAEliminar.siguiente;
        if (nodoAEliminar.siguiente != null) nodoAEliminar.siguiente.anterior = nodoAEliminar.anterior;
        this.cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Obtiene el dato de la lista en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato en el índice indicado.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public T dato(int indice) {
        if (indice < 0 || indice >= this.cantidadDatos) throw new ExcepcionLista("Indice inválido");
        return obtenerNodoEnIndice(indice).dato;
    }

    /**
     * Modifica el dato de la lista en el índice indicado
     * por el dato indicado por parámetro.
     *
     * @param indice Índice del dato a modificar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void modificarDato(T dato, int indice) {
        if (indice < 0 || indice >= cantidadDatos) throw new ExcepcionLista("Indice inválido");
        obtenerNodoEnIndice(indice).dato = dato;
    }

    /**
     * Obtiene el tamaño de la lista.
     *
     * @return el tamaño de la lista.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si la lista está vacía.
     *
     * @return true si la lista está vacía.
     */
    public boolean vacio() {
        return this.cantidadDatos == 0;
    }
    
    /**
     * Evalua si un dato se encuenta en la lista
     * @return true si efectivamente se encuentra en la lista.
     */
    public boolean contiene(T valor) {
      boolean respuesta = false;
      Nodo<T> actual = primero;

      while (actual != null) {
          if (actual.dato.equals(valor)) {
              respuesta = true;
          }
          actual = actual.siguiente;
      }

      return respuesta;
  }


    /**
     * Obtiene un iterador bidireccional posicionado
     * en el primer dato de la lista.
     *
     * @return el iterador.
     * @see Iterador
     */
    public Iterador<T> iterador() {
        return new IteradorLista<>(this, 0);
    }

    /**
     * Obtiene un iterador bidireccional posicionado
     * en el índice indicado por parámetro.
     *
     * @param indice Índice del nodo inicial del iterador.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @return el iterador.
     * @throws ExcepcionLista si el índice no es válido.
     * @see Iterador
     */
    public Iterador<T> iterador(int indice) {
        if (indice < 0 || indice > this.cantidadDatos) throw new ExcepcionLista("Indice inválido");
        return new IteradorLista<>(this, indice);
    }
    //--------------------------------------------------------------------------
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        Nodo<T> actual = this.primero;
        while (actual != null) {
            sb.append(actual.dato);  // usa el toString() del dato
            if (actual.siguiente != null) sb.append(" -> ");
            actual = actual.siguiente;
        }

        sb.append("]");
        return sb.toString();
    }

}