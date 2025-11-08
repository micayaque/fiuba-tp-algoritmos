package org.ayed.tda.lista;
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
        if (lista == null) {
            throw new ExcepcionLista("La lista a copiar no puede ser nula.");
        }
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;

        Nodo<T> actualOriginal = lista.primero;
        while (actualOriginal != null) {
            this.agregar(actualOriginal.dato);
            actualOriginal = actualOriginal.siguiente;
        }
    }

    /**
     * Agrega un dato al final de la lista.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nuevoNodo = new Nodo<>(dato);
        if (vacio()) {
            primero = nuevoNodo;
            ultimo = nuevoNodo;
        } else {
            ultimo.siguiente = nuevoNodo;
            nuevoNodo.anterior = ultimo;
            ultimo = nuevoNodo;
        }
        cantidadDatos++;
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
        if (indice < 0 || indice > cantidadDatos) {
            throw new ExcepcionLista("indice invalido");
        }
        if (indice == cantidadDatos) {
            agregar(dato); //agrego al final

        } else if (indice == 0){
            Nodo<T> nuevoNodo = new Nodo<>(dato, null, primero);
            if (primero != null) {
                primero.anterior = nuevoNodo;
            } else {
                ultimo = nuevoNodo;//si la lista estaba vacia el ultimo y primero son el mismo

            }
            primero = nuevoNodo;
            cantidadDatos++;
        } else {
            //insercion en el  medio
            Nodo<T> actual = getNodoEnIndice(indice);//metodo auxiliar

            Nodo<T> nuevoNodo = new Nodo<>(dato, actual.anterior, actual);
            actual.anterior.siguiente = nuevoNodo;
            actual.anterior = nuevoNodo;
            cantidadDatos++;
        }
    }
    //metodo auxiliar para encontrar el nodo por indice
    Nodo<T> getNodoEnIndice(int indice) {
        Nodo<T> actual;
        if (indice < cantidadDatos/2) {
            actual = primero;
            for(int i= 0; i < indice; i++) {
                actual = actual.siguiente;
            }
        } else {
            actual = ultimo;
            for (int i = cantidadDatos - 1; i > indice; i--) {
                actual = actual.anterior;

            }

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
        if (vacio()){
            throw new ExcepcionLista("la lista vacia");
        }
        T datoEliminado = ultimo.dato;
        if (cantidadDatos ==1 ){//si solo hay un solo elemento
            primero = null;
            ultimo = null;
        } else {
            ultimo = ultimo.anterior;
            ultimo.siguiente = null;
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
        if (indice <0 || indice >= cantidadDatos) {
            throw new ExcepcionLista("indice para eliminar invalido");

        }
        T datoEliminado;
        if (indice == 0){
            //elimino el primero
            datoEliminado = primero.dato;
            primero = primero.siguiente;
            if( primero != null) {
                primero.anterior = null;
            }else {
                //si la lista queda vacia
                ultimo = null;
            }
        } else if (indice == cantidadDatos - 1) {
            //elimino el ultimo
            datoEliminado = ultimo.dato;
            ultimo = ultimo.anterior;
            if( ultimo != null) {
                //si no era el unico elemento
                ultimo.siguiente = null;
            } else {
                //si queda vacia
                primero = null;
            }

        } else {
            //eliminar en el medio caso principal
            Nodo<T> actual = getNodoEnIndice(indice); //obtengo el nodo a elminar
            datoEliminado = actual.dato;
            actual.anterior.siguiente = actual.siguiente;
            if (actual.siguiente != null) {
                actual.siguiente.anterior = actual.anterior;

            }
        }
        cantidadDatos--;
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
        if (indice < 0 || indice >= cantidadDatos) { // <-- Asegúrate de que esta validación esté
            throw new ExcepcionLista("Indice de obtencion invalido: " + indice + ". Tamaño actual: " + cantidadDatos);
        }
        return getNodoEnIndice(indice).dato;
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
        if (indice < 0 || indice >= cantidadDatos) {
            throw new ExcepcionLista("Indice de obtencion invalido: " + indice + ". Tamaño actual: " + cantidadDatos);
        }
        getNodoEnIndice(indice).dato = dato;
    }

    /**
     * Obtiene el tamaño de la lista.
     *
     * @return el tamaño de la lista.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si la lista está vacía.
     *
     * @return true si la lista está vacía.
     */
    public boolean vacio() {
        return cantidadDatos == 0;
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
        if (indice < 0 || indice > cantidadDatos) {
            throw new ExcepcionLista("indice de iterador invalido");
        }
        return new IteradorLista<>(this, indice);
    }
}