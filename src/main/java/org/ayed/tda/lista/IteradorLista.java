package org.ayed.tda.lista;

import org.ayed.tda.iterador.ExcepcionNoHayDato;
import org.ayed.tda.iterador.Iterador;

class IteradorLista<T> implements Iterador<T> {
    private Lista<T> lista;
    private Nodo<T> cursor;
    private int indice;
    /**
     * Constructor de Iter.
     *
     * @param lista Lista a iterar.
     */
    IteradorLista(Lista<T> lista) {
        this(lista, 0);
    }

    /**
     * Constructor de Iter.
     *
     * @param lista  Lista a iterar.
     * @param indice Índice inicial del iterador.
     */
    IteradorLista(Lista<T> lista, int indice) {
        if (lista == null) {
            throw new ExcepcionLista("La lista para el iterador no puede ser nula.");
        }

        if (indice < 0 || indice > lista.cantidadDatos) {
            throw new ExcepcionLista("Índice de inicio del iterador inválido: " + indice);
        }

        this.lista = lista;
        this.indice = indice;

        // Posiciono el cursor 'actual' en el nodo correcto
        if (indice == lista.cantidadDatos) {
            this.cursor = null;
        } else {
            this.cursor = lista.getNodoEnIndice(indice);
        }
    }

    @Override
    public T dato() {
        if (cursor == null) {
            throw new ExcepcionNoHayDato("El iterador no está posicionado en un dato válido.");
        }
        return cursor.dato;
    }

    @Override
    public boolean haySiguiente() {
        return cursor != null;
    }

    @Override
    public void siguiente() {
        if (!haySiguiente()) {
            throw new ExcepcionNoHayDato("No hay más elementos para avanzar.");
        }
        cursor = cursor.siguiente;
        indice++;
    }

    @Override
    public boolean hayAnterior() {
        return indice > 0;
    }

    @Override
    public void anterior() {
        if (!hayAnterior()) {
            throw new ExcepcionNoHayDato("No hay elementos anteriores para retroceder.");
        }
        // Si el cursor es null, significa que estamos al final logico de la lista, despues dle ultimo
        // Para retroceder, el cursor debe ir al ultimo elemento de la lista.
        if (cursor == null) {
            cursor = lista.ultimo;
        } else { // Si cursor no es null, simplemente retrocede un nodo
            cursor = cursor.anterior;
        }
        indice--; // Decrementa el indice lógico
    }

    @Override
    public void agregar(T dato) {
        // Inserta el dato en la posición actual del iterador.
        // La lista  se encarga de la insercion y de ajustar sus punteros.
        lista.agregar(dato, indice);
        // Obtengo el nuevo nodo insertado
        cursor = lista.getNodoEnIndice(indice); // Reposicionar cursor para que apunte al nuevo elemento
        indice++; // Y el índice lógico avanza, como si se hubiera hecho un 'siguiente()' sobre el nuevo elemento.
    }

    @Override
    public void modificarDato(T dato) {
        if (cursor == null) {
            throw new ExcepcionNoHayDato("El iterador no está posicionado en un dato válido para modificar.");
        }
        cursor.dato = dato; // Modifica el dato del nodo directamente
    }

    @Override
    public T eliminar() {
        if (cursor == null) {
            throw new ExcepcionNoHayDato("El iterador no está posicionado en un dato válido para eliminar.");
        }
        T datoEliminado = cursor.dato; // Guardo el dato a retornar
        // Guardo el nodo que será el "siguiente" del iterador despues de la eliminacion
        Nodo<T> nodoParaPosicionarIterador = cursor.siguiente;
        lista.eliminar(indice);
        // Despues de la eliminacion, el cursor del iterador se actualiza.
        cursor = nodoParaPosicionarIterador;
        return datoEliminado;
    }
}
