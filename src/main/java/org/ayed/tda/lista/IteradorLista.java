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
        this.lista = lista;
        this.cursor = lista.primero;
        this.indice = 0;
    }

    /**
     * Constructor de Iter.
     *
     * @param lista  Lista a iterar.
     * @param indice Índice inicial del iterador.
     */
    IteradorLista(Lista<T> lista, int indice) {
        this.lista = lista;
        this.indice = indice;
        if (this.indice == this.lista.tamanio()) this.cursor = null;
        else this.cursor = this.lista.obtenerNodoEnIndice(indice);
    }

    @Override
    public T dato() {
        if (this.cursor == null) throw new ExcepcionNoHayDato("Lista vacía");
        return this.cursor.dato;
    }

    @Override
    public boolean haySiguiente() {
        return this.cursor != null;
    }

    @Override
    public void siguiente() {
        if (!this.haySiguiente()) throw new ExcepcionNoHayDato("No hay elemento siguiente.");
        this.cursor = this.cursor.siguiente;
        this.indice++;
    }

    @Override
    public boolean hayAnterior() {
        return this.indice > 0;
    }

    @Override
    public void anterior() {
        if (!this.hayAnterior()) throw new ExcepcionNoHayDato("No hay elemento anterior.");
        this.indice--;
        if (this.cursor == null) this.cursor = this.lista.ultimo;
        else this.cursor = this.cursor.anterior;
    }

    @Override
    public void agregar(T dato) {
        this.lista.agregar(dato, this.indice);
        this.indice++;
    }

    @Override
    public void modificarDato(T dato) {
        if (this.cursor == null) throw new ExcepcionNoHayDato("No hay dato para modificar.");
        this.cursor.dato = dato;
    }

    @Override
    public T eliminar() {
        if (this.cursor == null) throw new ExcepcionNoHayDato("No hay dato para eliminar.");
        T datoEliminado = this.cursor.dato;
        Nodo<T> nuevoCursor = this.cursor.siguiente;
        this.lista.eliminar(this.indice);
        this.cursor = nuevoCursor;
        return datoEliminado;
    }
}