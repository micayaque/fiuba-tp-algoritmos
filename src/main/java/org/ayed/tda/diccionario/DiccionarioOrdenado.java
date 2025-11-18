package org.ayed.tda.diccionario;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;

/**
 * Diccionario asociativo (clave, valor) que mantiene
 * el orden de los datos en base a su clave y al
 * comparador utilizado. Está implementado con un
 * árbol binario de búsqueda no balanceado.
 *
 * @param <C> El tipo de dato de la clave.
 *            Este tipo debe ser comparable.
 * @param <V> El tipo de dato del valor.
 *            Este tipo no necesita ser comparable obligatoriamente,
 *            pero puede ser útil para el usuario si se decide
 *            implementar métodos para consultar si un valor está
 *            en el diccionario.
 */
public class DiccionarioOrdenado<C, V> {
    private Nodo<C, V> raiz;
    private Comparador<C> comparador;
    private int cantidadDatos;

    /**
     * Constructor.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionDiccionario si el comparador es nulo.
     */
    public DiccionarioOrdenado(Comparador<C> comparador) {
        if (comparador == null) throw new ExcepcionDiccionario("El comparador no puede ser nulo.");
        this.comparador = comparador;
        this.raiz = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de DiccionarioOrdenado.
     * <p>
     * TIP: Implementar un método que clone un subárbol.
     *
     * @param diccionarioOrdenado Diccionario a copiar.
     *                            No puede ser nulo.
     * @throws ExcepcionDiccionario si el diccionario es nulo.
     */
    public DiccionarioOrdenado(DiccionarioOrdenado<C, V> diccionarioOrdenado) {
        if (diccionarioOrdenado == null) throw new ExcepcionDiccionario("El diccionario a copiar no puede ser nulo.");
        this.comparador = diccionarioOrdenado.comparador;
        this.cantidadDatos = diccionarioOrdenado.cantidadDatos;
        this.raiz = copiarArbolRecursivo(diccionarioOrdenado.raiz, null);

    }

    private Nodo<C, V> copiarArbolRecursivo(Nodo<C, V> nodoAntiguo, Nodo<C, V> padreNuevo) {
        Nodo<C, V> nuevoNodo = null;
        if (nodoAntiguo != null) {
            nuevoNodo = new Nodo<>(nodoAntiguo.clave, nodoAntiguo.valor, padreNuevo);
            nuevoNodo.hijoIzquierdo = copiarArbolRecursivo(nodoAntiguo.hijoIzquierdo, nuevoNodo);
            nuevoNodo.hijoDerecho = copiarArbolRecursivo(nodoAntiguo.hijoDerecho, nuevoNodo);
        }
        return nuevoNodo;
    }

    /**
     * Obtiene el sucesor inmediato del nodo.
     *
     * @param nodo Nodo inicial.
     * @return el sucesor inmediato.
     */
    private Nodo<C, V> obtenerSucesorInmediato(Nodo<C, V> nodo) {
        Nodo<C, V> actual = nodo.hijoDerecho;
        while (actual.hijoIzquierdo != null) actual = actual.hijoIzquierdo;
        return actual;
    }

    /**
     * Agrega un mapeo {clave, valor} al diccionario.
     * Si ya existía la clave en el diccionario, reemplaza
     * el valor anterior y lo devuelve.
     *
     * @param clave Clave a agregar.
     * @param valor Valor a agregar.
     * @return el valor anterior. Si no había un valor
     * anterior, devuelve null.
     */
    public V agregar(C clave, V valor) {
        V valorAnterior = null;
        Nodo<C, V> nuevoNodo = new Nodo<>(clave, valor);
        if (this.raiz == null) {
            this.raiz = nuevoNodo;
        } else {
            Nodo<C, V> actual = buscarNodo(clave);
            if (actual != null) {
                valorAnterior = actual.valor;
                actual.valor = valor;
            } else {
                insertarNodo(nuevoNodo);
            }
        }
        if(valorAnterior == null) this.cantidadDatos++;
        return valorAnterior;
    }

    private Nodo<C, V> buscarNodo(C clave) {
        Nodo<C, V> actual = this.raiz;
        boolean encontrado = false;
        while (actual != null && !encontrado) {
            int comparacion = this.comparador.comparar(clave, actual.clave);
            if (comparacion < 0) actual = actual.hijoIzquierdo;
            else if (comparacion > 0) actual = actual.hijoDerecho;
            else encontrado = true;
        }
        return actual;
    }

    private void insertarNodo(Nodo<C, V> nuevoNodo) {
        Nodo<C, V> padre = null;
        Nodo<C, V> actual = this.raiz;
        while (actual != null) {
            padre = actual;
            int comparacion = this.comparador.comparar(nuevoNodo.clave, actual.clave);
            if (comparacion < 0) actual = actual.hijoIzquierdo;
            else actual = actual.hijoDerecho;
        }
        int comparacion = this.comparador.comparar(nuevoNodo.clave, padre.clave);
        if (comparacion < 0) padre.hijoIzquierdo = nuevoNodo;
        else padre.hijoDerecho = nuevoNodo;
        nuevoNodo.padre = padre;
    }

    /**
     * Elimina un mapeo {clave, valor} del diccionario,
     * si existe. Si no existe, el diccionario queda en
     * el mismo estado.
     * <p>
     * NOTA: Para eliminar nodos interiores, se utiliza
     * el sucesor inmediato.
     *
     * @param clave Clave a eliminar.
     * @return el valor eliminado. Si no se eliminó
     * un valor, devuelve null.
     */
    public V eliminar(C clave) {
        V valorEliminado = null;
        Nodo<C, V> nodoAEliminar = buscarNodo(clave);
        if (nodoAEliminar != null) {
            valorEliminado = nodoAEliminar.valor;
            eliminarRecursivo(nodoAEliminar);
            this.cantidadDatos--;
        }
        return valorEliminado;
    }

    private void eliminarRecursivo(Nodo<C, V> nodoAEliminar) {
        if( nodoAEliminar.hijoIzquierdo == null && nodoAEliminar.hijoDerecho == null) {
            if (nodoAEliminar == this.raiz) {
                this.raiz = null;
            } else {
                if (nodoAEliminar == nodoAEliminar.padre.hijoIzquierdo) {
                    nodoAEliminar.padre.hijoIzquierdo = null;
                } else {
                    nodoAEliminar.padre.hijoDerecho = null;
                }
            }
        } else if (nodoAEliminar.hijoIzquierdo != null && nodoAEliminar.hijoDerecho != null) {
            Nodo<C, V> sucesor = obtenerSucesorInmediato(nodoAEliminar);
            nodoAEliminar.clave = sucesor.clave;
            nodoAEliminar.valor = sucesor.valor;
            eliminarRecursivo(sucesor);
        } else {
            Nodo<C, V> hijo = (nodoAEliminar.hijoIzquierdo != null) ? nodoAEliminar.hijoIzquierdo : nodoAEliminar.hijoDerecho;
            if (nodoAEliminar == this.raiz) {
                this.raiz = hijo;
                hijo.padre = null;
            } else {
                if (nodoAEliminar == nodoAEliminar.padre.hijoIzquierdo) {
                    nodoAEliminar.padre.hijoIzquierdo = hijo;
                } else {
                    nodoAEliminar.padre.hijoDerecho = hijo;
                }
                hijo.padre = nodoAEliminar.padre;
            }
        }    
    }

    /**
     * Obtiene un mapeo {clave, valor} del diccionario,
     * si existe.
     *
     * @param clave Clave a buscar.
     * @return el valor buscado. Si no existe, devuelve
     * null.
     */
    public V obtenerValor(C clave) {
        Nodo<C, V> nodo = buscarNodo(clave);
        return (nodo != null) ? nodo.valor : null;
    }

    /**
     * Devuelve el recorrido inorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> inorder() {
        Lista<Tupla<C, V>> recorrido = new Lista<>();
        inorderRecursivo(this.raiz, recorrido);
        return recorrido;
    }

    private void inorderRecursivo(Nodo<C, V> nodo, Lista<Tupla<C, V>> recorrido) {
        if (nodo != null) {
            inorderRecursivo(nodo.hijoIzquierdo, recorrido);
            recorrido.agregar(new Tupla<>(nodo.clave, nodo.valor));
            inorderRecursivo(nodo.hijoDerecho, recorrido);
        }
    }

    /**
     * Devuelve el recorrido preorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> preorder() {
        Lista<Tupla<C, V>> recorrido = new Lista<>();
        preorderRecursivo(this.raiz, recorrido);
        return recorrido;
    }

    private void preorderRecursivo(Nodo<C, V> nodo, Lista<Tupla<C, V>> recorrido) {
        if (nodo != null) {
            recorrido.agregar(new Tupla<>(nodo.clave, nodo.valor));
            preorderRecursivo(nodo.hijoIzquierdo, recorrido);
            preorderRecursivo(nodo.hijoDerecho, recorrido);
        }
    }

    /**
     * Devuelve el recorrido postorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> postorder() {
        Lista<Tupla<C, V>> recorrido = new Lista<>();
        postorderRecursivo(this.raiz, recorrido);
        return recorrido;
    }

    private void postorderRecursivo(Nodo<C, V> nodo, Lista<Tupla<C, V>> recorrido) {
        if (nodo != null) {
            postorderRecursivo(nodo.hijoIzquierdo, recorrido);
            postorderRecursivo(nodo.hijoDerecho, recorrido);
            recorrido.agregar(new Tupla<>(nodo.clave, nodo.valor));
        }
    }

    /**
     * Devuelve el recorrido en ancho del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> ancho() {
        Lista<Tupla<C, V>> recorrido = new Lista<>();
        Lista<Nodo<C, V>> cola = new Lista<>();
        if (this.raiz != null) cola.agregar(this.raiz);
        while (!cola.vacio()) {
            Nodo<C, V> nodoActual = cola.dato(0);
            cola.eliminar(0);
            recorrido.agregar(new Tupla<>(nodoActual.clave, nodoActual.valor));
            if (nodoActual.hijoIzquierdo != null) cola.agregar(nodoActual.hijoIzquierdo);
            if (nodoActual.hijoDerecho != null) cola.agregar(nodoActual.hijoDerecho);
        }
        return recorrido;
    }

    /**
     * Obtiene el tamaño del diccionario.
     *
     * @return el tamaño del diccionario.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si el diccionario está vacío.
     *
     * @return true si el diccionario está vacío.
     */
    public boolean vacio() {
        return this.cantidadDatos == 0;
    }

}
