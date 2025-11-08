package org.ayed.tda.vector;

public class VectorEstatico<T> {
    private final T[] datos;
    private final int tamanioFisico;
    private int tamanioLogico = 0;

    /**
     * Constructor de Vector Estático.
     *
     * @param tamanio Tamaño físico del vector.
     *                No puede ser negativo.
     * @throws ExcepcionVector si el tamaño físico es negativo.
     */
    @SuppressWarnings("unchecked")
    public VectorEstatico(int tamanio) {

        if (tamanio >= 0) {
            this.tamanioFisico = tamanio;
            this.datos = (T[]) new Object[tamanio];
        } else {
            throw new ExcepcionVector("Tamanio del vector no puede ser negativo");
        }
    }

    /**
     * Constructor de copia de Vector Estático.
     *
     * @param vectorEstatico Vector a copiar.
     *                       No puede ser nulo.
     * @throws ExcepcionVector si el vector es nulo.
     */
    @SuppressWarnings("unchecked")
    public VectorEstatico(VectorEstatico<T> vectorEstatico) {

        if (vectorEstatico == null) {
            throw new ExcepcionVector("El Vector es nulo");
        }
        this.tamanioFisico = vectorEstatico.tamanioFisico;
        this.tamanioLogico = vectorEstatico.tamanioLogico;
        this.datos = (T[]) new Object[tamanioFisico];
        //el ide me sugiere usar array copy pero dejo el for
        for (int i = 0; i < vectorEstatico.tamanioLogico; i++) {
            this.datos[i] = vectorEstatico.datos[i];
        }

    }

    /**
     * Agrega un dato al final del vector.
     *
     * @param dato Dato a agregar.
     * @throws ExcepcionVector si el vector está lleno.
     */
    public void agregar(T dato) {
        agregar(dato, tamanioLogico);
    }

    /**
     * Agrega un dato al vector en el índice indicado.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> [1, 3, 2, 7, 0]
     * agregar(9, 2);
     * >> [1, 3, 9, 2, 7, 0]
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño del vector.
     * @throws ExcepcionVector si el vector está lleno,
     *                         o si el índice no es válido.
     */
    public void agregar(T dato, int indice) {
        // Implementar.
        if (indice < 0 || indice > tamanioLogico) {//con el indice >= tamanioLogico me aseguro que no agregue en lugares separados del vector
            throw new ExcepcionVector("El indice esta fuera del rango del vector");
        }
        if (tamanioLogico == tamanioFisico) {
            throw new ExcepcionVector("Sin espacio en el vector");
        }
        for (int i = tamanioLogico - 1; i >= indice; i--) {
            datos[i + 1] = datos [i];
        }

        datos[indice] = dato;
        tamanioLogico++;

    }

    /**
     * Elimina el último dato del vector.
     *
     * @return el dato eliminado.
     * @throws ExcepcionVector si el vector está vacío.
     */
    public T eliminar() {

        return eliminar(tamanioLogico - 1);
    }

    /**
     * Elimina el dato del vector en el índice indicado.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> [1, 3, 2, 7, 0]
     * eliminar(1);
     * >> [1, 2, 7, 0]
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño del vector.
     * @return el dato eliminado.
     * @throws ExcepcionVector si el vector está vacío,
     *                         o si el índice no es válido.
     */
    public T eliminar(int indice) {

        if (indice < 0 || indice >= tamanioLogico) {//con el indice >= tamanioLogico me aseguro que el indice indicado este ocupado en el vector
            throw new ExcepcionVector("El indice esta fuera del rango permitido");
        }
        if (tamanioLogico <= 0) {
            throw new ExcepcionVector("El vector esta vacio");
        }
        T dato = datos[indice];

        for (int i = indice; i < tamanioLogico - 1; i++) {
            datos[i] = datos[i + 1];
        }
        datos[tamanioLogico - 1] = null;
        tamanioLogico--;
        return dato;

    }

    /**
     * Obtiene el dato del vector en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño del vector.
     * @return el dato en el índice indicado.
     * @throws ExcepcionVector si el índice no es válido.
     */
    public T dato(int indice) {


        if (indice < 0 || indice >= tamanioLogico) {//con el indice >= tamanioLogico me aseguro que el indice indicado este ocupado en el vector
            throw new ExcepcionVector("El indice esta fuera del rango permitido");
        }

        return datos[indice];
    }

    /**
     * Modifica el dato del vector en el índice indicado
     * por el dato indicado por parámetro.
     *
     * @param indice Índice del dato a modificar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño del vector.
     * @throws ExcepcionVector si el índice no es válido.
     */
    public void modificarDato(T dato, int indice) {

        if (indice < 0 || indice >= tamanioLogico) {//con el indice >= tamanioLogico me aseguro que el indice indicado este ocupado en el vector
            throw new ExcepcionVector("El indice esta fuera del rango permitido");
        }
        datos[indice] = dato;

    }

    /**
     * Obtiene el tamaño del vector.
     *
     * @return el tamaño del vector.
     */
    public int tamanio() {

        return tamanioLogico;
    }

    /**
     * Obtiene el tamaño máximo de datos del vector.
     *
     * @return el tamaño máximo del vector.
     */
    public int tamanioMaximo() {

        return tamanioFisico;
    }

    /**
     * Evalúa si el vector está vacío.
     *
     * @return true si el vector está vacío.
     */
    public boolean vacio() {

        return tamanioLogico == 0;
    }

    public void vaciarVector(){
        while (tamanio()>0){
            eliminar();
        }
    }
}
