package org.ayed.tda.lista;

public class Cola<T> {
    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Cola.
     */
    public Cola() {
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Cola.
     *
     * @param cola Cola a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la cola es nula.
     */
    public Cola(Cola<T> cola) {
        if (cola == null) throw new ExcepcionLista("Cola a copiar invalida");

        this.primero = null;
        this.cantidadDatos = 0;

        Nodo<T> actual = cola.primero;
        while (actual != null) {
            this.agregar(actual.dato);
            actual = actual.siguiente;
        }
    }

    /**
     * Agrega el dato al final de la cola.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nodoAgregar = new Nodo<>(dato);
        if(this.vacio()) {
            this.primero =  nodoAgregar;
            this.ultimo = nodoAgregar;
        } else {
            nodoAgregar.anterior = this.ultimo;
            this.ultimo.siguiente = nodoAgregar;
            this.ultimo = nodoAgregar;
        }
        this.cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T eliminar() {
        if(this.vacio()) throw new ExcepcionLista("Cola vacía");
        T datoEliminado = this.primero.dato;
        if(this.cantidadDatos == 1) {
            this.primero = null;
            this.ultimo = null;
        } else {
            this.primero = this.primero.siguiente;
        }
        this.cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Obtiene el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T siguiente() {
        if(this.vacio()) throw new ExcepcionLista("Cola vacía");
        return this.primero.dato;
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        return this.cantidadDatos == 0;
    }
}