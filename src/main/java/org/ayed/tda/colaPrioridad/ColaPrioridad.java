package org.ayed.tda.colaPrioridad;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.vector.Vector;

public class ColaPrioridad<T> {
    // NOTA: Implementar el vector con factor-of-two
    // para tener complejidades logarítmicas.
    private Vector<T> datos;
    private Comparador<T> comparador;

    /**
     * Constructor de ColaPrioridad.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionColaPrioridad si el comparador es nulo.
     */
    public ColaPrioridad(Comparador<T> comparador) {
        if (comparador == null) throw new ExcepcionColaPrioridad("El comparador no puede ser nulo.");
        this.comparador = comparador;
        this.datos = new Vector<>();
    }

    /**
     * Constructor de copia de ColaPrioridad.
     *
     * @param colaPrioridad Cola a copiar.
     *                      No puede ser nula.
     * @throws ExcepcionColaPrioridad si la cola es nula.
     */
    public ColaPrioridad(ColaPrioridad<T> colaPrioridad) {
        if (colaPrioridad == null) throw new ExcepcionColaPrioridad("La cola de prioridad no puede ser nula.");
        this.comparador = colaPrioridad.comparador;
        this.datos = new Vector<>(colaPrioridad.datos);
    }

    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia arriba, comparando el dato actual
     * con su padre, hasta cumplir con el invariante.
     * Inicia en el último dato del vector.
     */
    private void heapificarHaciaArriba() {
        int indiceDatoActual = this.datos.tamanio() - 1;
        int indicePadreActual = (indiceDatoActual - 1) / 2;
        
        T datoActual = this.datos.dato(indiceDatoActual);
        T datoPadreActual = this.datos.dato(indicePadreActual);
        
        while (indiceDatoActual > 0 && this.comparador.comparar(datoActual, datoPadreActual) > 0) {
            this.datos.modificarDato(datoPadreActual, indiceDatoActual);
            this.datos.modificarDato(datoActual, indicePadreActual);

            indiceDatoActual = indicePadreActual;
            indicePadreActual = (indiceDatoActual - 1) / 2;

            datoActual = this.datos.dato(indiceDatoActual);
            datoPadreActual = this.datos.dato(indicePadreActual);
        }
    }

    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia abajo, comparando el dato actual
     * con el hijo con mayor prioridad, hasta cumplir con el
     * invariante. Inicia en el primer dato del vector.
     */
    private void heapificarHaciaAbajo() {
        int indiceActual = 0;
        boolean debeSeguirBajando = true;
        int indiceHijoIzquierdo = (2 * indiceActual) + 1;

        while (indiceHijoIzquierdo < this.datos.tamanio() && debeSeguirBajando) {
            int indiceHijoPrioritario = indiceHijoIzquierdo;
            int indiceHijoDerecho = (2 * indiceActual) + 2;
            boolean tieneHijoDerecho = indiceHijoDerecho < this.datos.tamanio();
            if (tieneHijoDerecho) {
                if (this.comparador.comparar(this.datos.dato(indiceHijoDerecho), this.datos.dato(indiceHijoIzquierdo)) > 0)
                    indiceHijoPrioritario = indiceHijoDerecho;
            }
            T datoActual = this.datos.dato(indiceActual);
            T datoHijoPrioritario = this.datos.dato(indiceHijoPrioritario);

            if (this.comparador.comparar(datoActual, datoHijoPrioritario) < 0) {
                this.datos.modificarDato(datoHijoPrioritario, indiceActual);
                this.datos.modificarDato(datoActual, indiceHijoPrioritario);
                indiceActual = indiceHijoPrioritario;
                indiceHijoIzquierdo = (2 * indiceActual) + 1;
            } else {
                debeSeguirBajando = false; 
            }
        }
    }

    /**
     * Agrega el dato a la cola, manteniendo el invariante
     * del Heap.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        this.datos.agregar(dato);
        this.heapificarHaciaArriba();
    }

    /**
     * Elimina el siguiente dato de la cola (mayor prioridad),
     * manteniendo el invariante del Heap.
     *
     * @return el dato con mayor prioridad en la cola.
     * @throws ExcepcionColaPrioridad si la cola está vacía.
     */
    public T eliminar() {
        if (this.vacio()) throw new ExcepcionColaPrioridad("La cola de prioridad está vacía.");
        T datoAEliminar = this.datos.dato(0);

        T ultimoDato = this.datos.dato(this.datos.tamanio() - 1);
        this.datos.modificarDato(ultimoDato, 0);
        this.datos.eliminar(this.datos.tamanio() - 1);
        this.heapificarHaciaAbajo();

        return datoAEliminar;
    }

    /**
     * Obtiene el siguiente dato de la cola (mayor prioridad).
     *
     * @return el dato con mayor prioridad en la cola.
     * @throws ExcepcionColaPrioridad si la cola está vacía.
     */
    public T siguiente() {
        if (this.vacio()) throw new ExcepcionColaPrioridad("La cola de prioridad está vacía.");
        return this.datos.dato(0);
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        return this.datos.tamanio();
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        return this.datos.vacio();
    }
}
