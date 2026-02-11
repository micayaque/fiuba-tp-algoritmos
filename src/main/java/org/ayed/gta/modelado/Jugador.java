package org.ayed.gta.modelado;

import java.io.FileWriter;

import org.ayed.gta.util.ExcepcionJugador;
import org.ayed.tda.vector.Vector;

public class Jugador {
    private String nombre;
    private double dinero;
    private Garaje garaje;
    private int diaActual;

    /**
     * Crea un nuevo jugador con la configuración inicial.
     * Inicializa:
     * - Dinero: $5000.
     * - Día: 1.
     * - Garaje: Nuevo garaje con un vehículo inicial (Fiat).
     *
     * @param nombre El nombre del jugador.
     */
    public Jugador(String nombre) {
        this.nombre = nombre;
        this.dinero = 5000; 
        this.garaje = new Garaje();
        this.diaActual = 1;
        this.garaje.agregarVehiculo(new Auto("Primer auto", 1500, 40, 0, 60, "Fiat"));
    }

    /**
     * Obtiene la cantidad total de vehículos que posee el jugador.
     * Método delegado para no exponer la instancia interna del Garaje.
     *
     * @return El número de vehículos en el garaje.
     */
    public int cantidadVehiculos() {
        return this.garaje.obtenerTamanio();
    }

    /**
     * Calcula el costo total diario de mantener todos los vehículos del jugador.
     * Se utiliza al finalizar el día para descontar dinero.
     *
     * @return El costo total de mantenimiento.
     */
    public double calcularMantenimientoDiario() {
        return this.garaje.obtenerCostoMantenimiento();
    }

    /**
     * Obtiene la lista de vehículos (Vector) del jugador.
     * Método delegado para operaciones de búsqueda o listado.
     *
     * @return El vector con los vehículos del jugador.
     */
    public Vector<Vehiculo> obtenerListaVehiculos() {
        return this.garaje.obtenerVehiculos();
    }
    
    /**
     * Obtiene el nombre del jugador.
     * @return El nombre del jugador.
     */
    public String obtenerNombre() { 
        return this.nombre;
    }
    
    /**
     * Obtiene la cantidad de dinero disponible.
     * @return El dinero actual del jugador.
     */
    public double obtenerDinero() { 
        return this.dinero;
    }

    /**
     * Obtiene los créditos disponibles en el garaje del jugador.
     * Delega la consulta al objeto Garaje.
     * @return La cantidad de créditos.
     */
    public int obtenerCreditosGaraje() { 
        return this.garaje.getCreditos(); 
    }


    /**
     * Obtiene la instancia del garaje asociado al jugador.
     * Permite acceder a las operaciones de gestión de vehículos.
     * @return El objeto Garaje del jugador.
     */
    public Garaje obtenerGaraje() { 
        return this.garaje; 
    }


    /**
     * Acredita una recompensa al jugador tras completar una misión o recoger una recompensa.
     * Suma dinero al jugador y créditos a su garaje.
     *
     * @param dinero   La cantidad de dinero a sumar.
     * @param creditos La cantidad de créditos a sumar al garaje.
     */
    public void recibirRecompensa(double dinero, int creditos) {
        this.dinero += dinero;
        this.garaje.agregarCreditos(creditos);
    }

    /**
     * Descuenta dinero del saldo del jugador.
     * Valida que el jugador tenga fondos suficientes.
     *
     * @param monto La cantidad a restar.
     * @throws ExcepcionJugador Si el monto es mayor al dinero disponible.
     */
    public void descontarDinero(double monto) {
        if (monto < 0) throw new ExcepcionJugador("No se puede descontar una cantidad negativa.");
        if (monto > this.dinero) throw new ExcepcionJugador("Dinero insuficiente. Tenés $" + this.dinero + " y se requieren $" + monto);
        this.dinero -= monto;
    }

    /**
     * Agrega dinero al jugador (ej. por ventas).
     *
     * @param monto La cantidad a sumar.
     */
    public void agregarDinero(double monto) {
        this.dinero += monto;
    }

    /**
     * Establece el dinero del jugador a un valor específico.
     * Útil para cargar partidas guardadas.
     *
     * @param monto El nuevo dinero total del jugador.
     */
    public void establecerDinero(double monto) {
        this.dinero = monto;
    }

    /**
     * Agrega un vehículo al garaje del jugador.
     * Delega la acción al garaje, que maneja la capacidad y la zona de espera.
     *
     * @param v El vehículo a agregar.
     */
    public void agregarVehiculo(Vehiculo v) {
        this.garaje.agregarVehiculo(v);
    }

    /**
     * Obtiene el número del día actual en el juego.
     * @return El día actual.
     */
    public int obtenerDiaActual() {
        return diaActual;
    }

    /**
     * Establece el día actual del juego.
     * Útil para la carga de partidas.
     *
     * @param dia El número de día a establecer.
     */
    public void establecerDiaActual(int dia) {
        this.diaActual = dia;
    }

    /**
     * Avanza el tiempo del juego en un día.
     * Incrementa el contador de día actual en 1.
     */
    public void avanzarDia() {
        this.diaActual++;
    }


    /**
     * Delega la exportación de los datos del garaje.
     * @param writer El FileWriter donde se escribirán los datos.
     */
    public void guardarDatosVehiculos(FileWriter writer) {
        this.garaje.exportarCSV(writer);
    }

    /**
     * Delega la importación de los datos de los vehículos desde un archivo.
     * Permite cargar el estado del garaje.
     *
     * @param rutaArchivo La ruta del archivo CSV a leer.
     */
    public void cargarDatosVehiculos(String rutaArchivo) {
        this.garaje.cargarDesdeCSV(rutaArchivo);
    }
    
}