package org.ayed.gta.modelado;

import org.ayed.gta.util.TipoVehiculo;

public abstract class Vehiculo {
    protected static final int COSTO_LITRO = 1;
    private static final double COSTO_MOVIMIENTO_GASOLINA = 1.0;
    private static final double COSTO_MOVIMIENTO_KM = 1.0;

    private String nombre;
    private int precio;
    private int capacidadGasolina;
    private double kilometraje;
    private double velocidadMaxima;

    private double gasolinaActual;

    protected TipoVehiculo tipo;

    private String marca;

    /**
     * Constructor de Vehiculo.
     * Pre: Los parámetros no son nulos y los valores numéricos son >= 0.
     * Post: Se crea una nueva instancia de Vehiculo con los datos provistos.
     *
     * @param nombre            El nombre del vehículo.
     * @param precio            El valor del vehículo.
     * @param capacidadGasolina La capacidad del tanque de gasolina en litros.
     * @param kilometraje       El kilometraje del vehículo.
     * @param velocidadMaxima   La velocidad máxima del vehículo.
     */
    public Vehiculo(String nombre, int precio, int capacidadGasolina,  double kilometraje, double velocidadMaxima, String marca, TipoVehiculo tipo) {
        this.nombre = nombre;
        this.precio = precio;
        this.capacidadGasolina = capacidadGasolina;
        this.kilometraje = kilometraje;
        this.velocidadMaxima = velocidadMaxima;
        this.gasolinaActual = capacidadGasolina;
        this.marca = marca;
        this.tipo = tipo;
    }

    /**
     * Obtiene el tipo de vehículo.
     * @return El enum correspondiente al tipo (AUTO, MOTO, EXOTICO).
     */
    public TipoVehiculo obtenerTipo() {
        return this.tipo;
    }

    /**
     * Obtiene la marca del vehículo.
     * @return La marca del vehículo.
     */
    public String obtenerMarca() {
        return this.marca;
    }

    /**
     * Obtiene el kilometraje actual acumulado.
     * @return El kilometraje del vehículo.
     */
    public double obtenerKilometraje() {
        return this.kilometraje;
    }

    /**
     * Carga combustible en el tanque respetando la capacidad máxima.
     * Si los litros a cargar exceden el espacio disponible, solo se carga hasta llenar el tanque.
     * @param litrosACargar La cantidad de litros que se intenta cargar.
     * @return La cantidad de litros que realmente se cargaron (puede ser menor a lo solicitado si se llenó el tanque).
     */
    public double cargarTanque(double litrosACargar) {
        double espacio = capacidadGasolina - gasolinaActual;
        double aAgregar = Math.min(litrosACargar, espacio);
        this.gasolinaActual += aAgregar;
        return aAgregar;
    }

    /**
     * Llena el tanque de combustible al máximo de su capacidad.
     * @return La cantidad de litros que se necesitaron para llenar el tanque.
     */
    public double cargarTanqueCompleto() {
        return this.cargarTanque(this.capacidadGasolina - this.gasolinaActual);
    }

    /**
     * Obtiene la cantidad actual de gasolina en el tanque.
     * @return Los litros de gasolina actuales.
     */
    public double obtenerGasolinaActual() {
        return this.gasolinaActual;
    }

    /**
     * Establece la cantidad de gasolina actual.
     * Utilizado principalmente durante la carga de datos.
     * @param gasolinaActual La cantidad de gasolina a establecer.
     */
    public void establecerGasolinaActual(double gasolinaActual) {
        this.gasolinaActual = gasolinaActual;
    }

    /**
     * Simula el avance del vehículo en una unidad de movimiento.
     * Consume combustible y aumenta el kilometraje.
     */
    public void avanzar() {
        this.gasolinaActual -= COSTO_MOVIMIENTO_GASOLINA;
        this.kilometraje += COSTO_MOVIMIENTO_KM;;
    }

    /**
     * Obtiene la velocidad máxima del vehículo.
     * @return La velocidad máxima.
     */
    public double obtenerVelocidadMaxima() {
        return this.velocidadMaxima;
    }

    /**
     * Obtiene el nombre del vehículo.
     * Pre: El vehículo fue inicializado.
     * Post: Se devuelve el nombre del vehículo.
     * @return El nombre del vehículo.
     */
    public String obtenerNombre() {
        return this.nombre;
    }

    /**
     * Obtiene el precio del vehículo.
     * Pre: El vehículo fue inicializado.
     * Post: Se devuelve el precio del vehículo.
     * @return El precio del vehículo.
     */
    public int obtenerPrecio() {
        return this.precio;
    }

    /**
     * Obtiene la cantidad de ruedas del vehículo.
     * Pre: El vehículo fue inicializado.
     * Post: Devuelve 4 si es AUTO, 2 si es MOTO.
     * @return La cantidad de ruedas del vehículo.
     */
    public abstract int obtenerCantidadRuedas();

    /**
     * Obtiene la capacidad de gasolina del vehículo.
     * Pre: El vehículo fue inicializado.
     * Post: Se devuelve la capacidad de gasolina en litros.
     * @return La capacidad de gasolina del vehículo.
     */
    public int obtenerCapacidadGasolina() {
        return this.capacidadGasolina;
    }

    /**
     * Calcula y obtiene el costo diario de mantenimiento del vehículo.
     * costoPorRueda * cantidadRuedas) + (costoPorLitro * capacidadGasolina).
     * Pre: El vehículo fue inicializado.
     * Post: Se devuelve el costo total de mantenimiento.
     * @return El costo de mantenimiento del vehículo.
     */
    public abstract int obtenerCostoMantenimiento();
    
    /**
     * Muestra la información completa del vehículo por consola.
     * Pre: El vehículo fue inicializado.
     * Post: Se imprime en consola los detalles del vehículo.
     */
    public void mostrarInformacion() {
        System.out.println(
                "Nombre: " + this.obtenerNombre() + "\n" +
                        "Precio: " + this.obtenerPrecio() + "\n" +
                        "Cantidad de ruedas: " + this.obtenerCantidadRuedas() + "\n" +
                        "Capacidad de gasolina: " + this.obtenerCapacidadGasolina() + "\n" +
                        "Kilometraje: " + this.obtenerKilometraje() + "\n" +
                        "Velocidad máxima: " + this.obtenerVelocidadMaxima() + "\n"
        );
    }

    /**
     * Genera un String formateado en CSV con los datos del vehículo.
     * Formato: NOMBRE, PRECIO, TIPO, CANTIDAD_RUEDAS, CAPACIDAD_GASOLINA, KILOMETRAJE, VELOCIDAD_MAXIMA, MARCA, GASOLINA_ACTUAL
     * Pre: El vehículo fue inicializado.
     * Post: Se devuelve un String listo para ser escrito en un archivo CSV.
     * @return Un String con formato CSV.
     */
    public String infoExportar() {
        return this.obtenerNombre() + ", " +
               this.obtenerPrecio() + ", " +
               this.tipo.name() + ", " +
               this.obtenerCantidadRuedas() + ", " +
               this.obtenerCapacidadGasolina() + ", " +
               this.obtenerKilometraje() + ", " +
               this.obtenerVelocidadMaxima() + ", " +
               this.obtenerMarca() + ", " +
               this.obtenerGasolinaActual() + "\n";
    }
}