package org.ayed.gta.modelado;

public class Jugador {
    private String nombre;
    private double dinero;
    private Garaje garaje;
    private int diaActual;

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.dinero = 5000; 
        this.garaje = new Garaje();
        this.diaActual = 1;
        this.garaje.agregarVehiculo(new Auto("Primer auto", 1500, 40, 0, 60, "Fiat"));
    }

    public String obtenerNombre() { 
        return nombre;
    }
    
    public double obtenerDinero() { 
        return dinero; 
    }

    public int obtenerCreditosGaraje() { 
        return garaje.getCreditos(); 
    }

    public Garaje obtenerGaraje() { 
        return garaje; 
    }


    public void recibirRecompensa(double dinero, int creditos) {
        this.dinero += dinero;
        this.garaje.agregarCreditos(creditos);
    }

    public void descontarDinero(double monto) {
        this.dinero -= monto;
    }

    public void agregarDinero(double monto) {
        this.dinero += monto;
    }

    public void establecerDinero(double monto) {
        this.dinero = monto;
    }

    public void agregarVehiculo(Vehiculo v) {
        this.garaje.agregarVehiculo(v);
    }

    public void eliminarVehiculo(String nombre) {
        this.garaje.eliminarVehiculo(nombre);
    }

    public int obtenerDiaActual() {
        return diaActual;
    }

    public void establecerDiaActual(int dia) {
        this.diaActual = dia;
    }

    public void avanzarDia() {
        this.diaActual++;
    }

    
}