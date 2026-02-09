package org.ayed.gta.medicion;

public class ResultadoBusqueda {
    private final boolean encontrado;
    private final int distancia;
    private final long tiempoNs;
    private final int verticesProcesados;
    private final int relajaciones;

    public ResultadoBusqueda(boolean encontrado, int distancia, long tiempoNs, int verticesProcesados, int relajaciones) {
        this.encontrado = encontrado;
        this.distancia = distancia;
        this.tiempoNs = tiempoNs;
        this.verticesProcesados = verticesProcesados;
        this.relajaciones = relajaciones;
    }

    public boolean encontrado() {
        return this.encontrado;
    }

    public int obtenerDistancia() {
        return this.distancia;
    }

    public long obtenerTiempoNs() {
        return this.tiempoNs;
    }

    public int obtenerVerticesProcesados() {
        return this.verticesProcesados;
    }

    public int obtenerRelajaciones() {
        return this.relajaciones;
    }
}
