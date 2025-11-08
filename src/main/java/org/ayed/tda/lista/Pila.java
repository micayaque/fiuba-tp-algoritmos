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
          if (pila == null) {
            throw new ExcepcionLista("Pila a copiar invalida");
          } 
          else if(pila.vacio()) {
            this.ultimo = null;
            this.cantidadDatos = 0;
          } 
          else {
            Pila<T> pilaAuxiliar = new Pila<T> ();
            Nodo<T> ultimoAuxiliar = pila.ultimo;
            
            while (ultimoAuxiliar != null) {
              pilaAuxiliar.agregar(ultimoAuxiliar.dato);
              ultimoAuxiliar = ultimoAuxiliar.anterior;
            }
            this.ultimo = null;
            this.cantidadDatos = 0;
            
            while(!pilaAuxiliar.vacio()) {
              agregar(pilaAuxiliar.eliminar());
            }
          }
      }
    
    /**
     * Agrega el dato al final de la pila.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {

        Nodo<T> datoAgregar = new Nodo<T>(dato, ultimo, null);
        if (cantidadDatos > 0) {
          ultimo.siguiente = datoAgregar;
        }
        ultimo = datoAgregar;
        cantidadDatos ++;
    }

    /**
     * Elimina el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T eliminar() {
      if (cantidadDatos == 0) {
        throw new ExcepcionLista("Pila vacia");
      }
      T dato = ultimo.dato;
      ultimo = ultimo.anterior; 
      cantidadDatos --;
      return dato;
    }

    /**
     * Obtiene el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T siguiente() {
        if (cantidadDatos == 0) {
          throw new ExcepcionLista("Pila vacia.");
        }
        return ultimo.dato;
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
