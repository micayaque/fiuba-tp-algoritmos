package org.ayed.tda.lista;

public class Pila<T> {

    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Pila.
     */
    public Pila() {
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Pila.
     *
     * @param pila Pila a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la pila es nula.
     */
    public Pila(Pila<T> pila) {
        if (pila == null) throw new ExcepcionLista("Pila a copiar invalida");

        Pila<T> pilaAuxiliar = new Pila<T> ();
        Nodo<T> actual = pila.ultimo;
        while(actual != null) {
            pilaAuxiliar.agregar(actual.dato);
            actual = actual.siguiente;
        }

        this.ultimo = null;
        this.cantidadDatos = 0;

        actual = pilaAuxiliar.ultimo;
        while (actual != null){
            this.agregar(actual.dato);
            actual = actual.siguiente;
        }
    }

    /**
     * Agrega el dato al final de la pila.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> datoAgregar = new Nodo<T>(dato, null, this.ultimo);
        this.ultimo = datoAgregar;
        this.cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T eliminar() {
        if (this.vacio()) throw new ExcepcionLista("Pila vacia");
        Nodo<T> nodoEliminar = this.ultimo;
        T datoEliminar = nodoEliminar.dato;
        this.ultimo = nodoEliminar.siguiente;
        nodoEliminar = null;
        this.cantidadDatos--;
        return datoEliminar;
    }

    /**
     * Obtiene el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T siguiente() {
        if(this.vacio()) throw new ExcepcionLista("Pila vacia.");
        return this.ultimo.dato;
    }

    /**
     * Obtiene el tamaño de la pila.
     *
     * @return el tamaño de la pila.
     */
    public int tamanio() {
        return cantidadDatos;
    }

    /**
     * Evalúa si la pila está vacía.
     *
     * @return true si la pila está vacía.
     */
    public boolean vacio() {
        return cantidadDatos == 0;
    }
}