package org.ayed.gta;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.Scanner;

import org.ayed.tda.lista.Cola;
import org.ayed.tda.vector.Vector;

public class Garaje {

    private static final int CAPACIDAD_INICIAL = 5;
    private static final int CREDITOS_INICIALES = 0;
    private static final int COSTO_MEJORA = 50;
    private static final int NO_ENCONTRADO = -1;

    private int capacidad;
    private Vector<Vehiculo> vehiculos;
    private double creditos;

    private Cola<Vehiculo> zonaDeEspera;

    /**
     * Constructor por defecto de Garaje.
     */
    public Garaje() {
        this.capacidad = CAPACIDAD_INICIAL;
        this.vehiculos = new Vector<>();
        this.creditos = CREDITOS_INICIALES;
        this.zonaDeEspera = new Cola<>();
    }

    public void cargaMasiva() {
        double costoCarga = 0;
        for (int i = 0; i < this.vehiculos.tamanio(); i++) costoCarga += (this.vehiculos.dato(i).getCapacidadGasolina() - this.vehiculos.dato(i).getGasolinaActual());
        if (costoCarga > this.creditos) throw new ExcepcionGaraje("No hay créditos suficientes para cargar todos los vehículos.");
        for (int i = 0; i < this.vehiculos.tamanio(); i++) this.creditos -= this.vehiculos.dato(i).cargarTanqueCompleto();
    }

    /**
     * Obtiene la capacidad del garaje.
     * Pre: El garaje fue inicializado previamente.
     * Post: Se obtiene la capacidad del garaje.
     * @return la capacidad del garaje.
     */
    public int getCapacidad() {
        return capacidad;
    }

    /**
     * Obtiene la cantidad de créditos disponibles.
     * Pre: El garaje fue inicializado previamente.
     * Post: Se obtiene la cantidad de créditos disponibles.
     * @return la cantidad de créditos disponibles.
     */
    public double getCreditos() {
        return creditos;
    }

    /**
     * Agrega un vehículo al garaje.
     * Pre: El vehículo no debe ser null. Si el garaje está lleno y hay al menos 50 créditos, se mejora el garaje automáticamente.
     * Post: Se agrega el vehículo al garaje.
     * @param vehiculo el vehículo a agregar.
     * @throws ExcepcionGaraje si no hay espacio en el garaje y no hay créditos suficientes para mejorarlo.
     */
    public void agregarVehiculo(Vehiculo vehiculo) {
        if (this.vehiculos.tamanio() < this.capacidad) this.vehiculos.agregar(vehiculo);
        else this.zonaDeEspera.agregar(vehiculo);
    }        

    /**
     * Elimina un vehículo del garaje.
     * Pre: El vehículo con el nombre indicado debe existir en el garaje.
     * Post: Se elimina el vehículo del garaje.
     * @param nombre el nombre del vehículo a eliminar.
     * @throws ExcepcionGaraje si el vehículo con el nombre indicado no existe en el garaje.
     */
    public void eliminarVehiculo(String nombre) {
        int indiceVehiculo = buscarVehiculo(nombre);
        boolean existe = indiceVehiculo != NO_ENCONTRADO;
        if(!existe) {
            throw new ExcepcionGaraje("El vehículo con nombre " + nombre + " no existe en el garaje.");
        } else {
            vehiculos.eliminar(indiceVehiculo);
        }
    }

    private int buscarVehiculo(String nombre) {
        boolean encontrado = false;
        int i = 0;
        while(!encontrado && i < this.vehiculos.tamanio()){
            if (this.vehiculos.dato(i).getNombre().equals(nombre)) encontrado = true;
            i++;
        }
        return encontrado ? i-1 : NO_ENCONTRADO;
    }

    /**
     * Agrega créditos al garaje.
     * Pre: La cantidad de créditos a agregar es >= 0.
     * Post: Se agregan los créditos al garaje.
     * @param creditos la cantidad de créditos a agregar.
     * @throws ExcepcionGaraje si la cantidad de créditos es negativa.
     */
    public void agregarCreditos(int creditos) {
        if(creditos < 0) throw new ExcepcionGaraje("No se pueden agregar créditos negativos.");
        this.creditos += creditos;
    }

    /**
     * Mejora la capacidad del garaje.
     * Pre: Hay al menos 50 créditos disponibles.
     * Post: Se mejora la capacidad del garaje en 1 y se descuentan 50 créditos.
     * @throws ExcepcionGaraje si no hay créditos suficientes para mejorar el garaje.
     */
    public void mejorarGaraje() {
        if(this.creditos < COSTO_MEJORA) throw new ExcepcionGaraje("No hay créditos suficientes para mejorar el garaje.");
        this.capacidad++;
        this.creditos -= COSTO_MEJORA;

        actualizarZonaDeEspera();
    }

    private void actualizarZonaDeEspera() {
        while (this.vehiculos.tamanio() < this.capacidad && !this.zonaDeEspera.vacio()) {
            Vehiculo vehiculoAgregar = this.zonaDeEspera.eliminar();
            this.vehiculos.agregar(vehiculoAgregar);
        }
    }

    /**
     * Obtiene el valor total de los vehículos en el garaje.
     * Pre: El garaje fue inicializado previamente.
     * Post: Se obtiene el valor total de los vehículos en el garaje.
     * @return el valor total de los vehículos en el garaje.
     */
    public int obtenerValorTotal() {
        int res = 0;
        for (int i = 0; i < this.vehiculos.tamanio(); i++) {
            res += this.vehiculos.dato(i).getPrecio();
        }
        return res;
    }

    /**
     * Obtiene el costo de mantenimiento del garaje.
     * Pre: El garaje fue inicializado previamente.
     * Post: Se obtiene el costo de mantenimiento del garaje.
     * @return el costo de mantenimiento del garaje.
     */
    public int obtenerCostoMantenimiento() {
        int res = 0;
        for (int i = 0; i < this.vehiculos.tamanio(); i++) {
            res += this.vehiculos.dato(i).obtenerCostoMantenimiento();
        }
        return res;
    }

    /**
     * Muestra todos los vehículos.
     */
    public void mostrarVehiculos() {
        for (int i = 0; i < this.vehiculos.tamanio(); i++) {
            System.out.println("\n******* VEHÍCULO " + (i + 1) + " *******\n");
            this.vehiculos.dato(i).mostrarInformacion();
        }
    }

    /**
     * genera un String con toda la informacion del garaje lista para ser guardada en un archivo
     * @return un String con formato CSV que representa el estado del objeto
     */
    public String generarDataParaGuardado() {
        StringBuilder sb = new StringBuilder();
        //cabecera del garaje
        sb.append(this.capacidad).append(", ").append(this.creditos).append(",\n");
        //vehiculos en el garaje
        for (int i = 0; i < this.vehiculos.tamanio(); i++) {
            Vehiculo vehiculoAGuardar = this.vehiculos.dato(i);
            sb.append(vehiculoAGuardar.infoExportar());
        }
        //vehiculos en zona de espera
        sb.append("EN ZONA DE ESPERA:"); // marco que lo siguiente estan en zona de espera
        Cola<Vehiculo> colaAuxiliar = new Cola<>(this.zonaDeEspera);
        while (!colaAuxiliar.vacio()) {
            Vehiculo actual = colaAuxiliar.eliminar(); //se elimina de la cola y se guarda en actual
            sb.append(actual.infoExportar()); //se agrega
        }
        return sb.toString();

    }

    /**
     * Restaura el estado del garaje leyendo desde un escaner ya abierto
     * el metodo asume que el puntero del escaner esta al inicio de los datos
     * @param scanner el scanner que viene desde la clase Juego
     */
    public void restaurarEstado(Scanner scanner){
        if (scanner.hasNextLine()) {
            procesarPrimeraLinea(scanner.nextLine().trim());
        }
        boolean modoZonaDeEspera = false;

        while(scanner.hasNextLine()) {
            String linea = scanner.nextLine().trim();
            if (linea.equals("EN ZONA DE ESPERA:")) {
                modoZonaDeEspera = true;
            } else if(!linea.isEmpty()) {
                procesarLineaVehiculo(linea, modoZonaDeEspera);
            }
        }
    }

    /**
     * proceda la línea de texto como un vehículo y lo almacena en la lista correspondiente.
     * @param linea string CSV que representa un vehículo.
     * @param forzarZonaDeEspera Indica si se ha activado el modo de carga en zona de espera
     */
    private void procesarLineaVehiculo(String linea, boolean forzarZonaDeEspera) {
        Vehiculo vehiculoResultante = crearVehiculoDesdeCSV(linea);

        if (vehiculoResultante != null) {
            // veo el espacio de garaje y si hay zona de espera
            boolean hayEspacio = this.vehiculos.tamanio() < this.capacidad;
            boolean debeIrAlPrincipal = !forzarZonaDeEspera && hayEspacio;

            if (debeIrAlPrincipal) {
                this.vehiculos.agregar(vehiculoResultante);
            } else {
                // si garage esta lleno el vehiculo ira a zona de espera
                this.zonaDeEspera.agregar(vehiculoResultante);
            }
        }
    }



    /**
     * Convierte una linea de CSV en un objeto Vehiculo
     */
    private Vehiculo crearVehiculoDesdeCSV(String linea) {
        Vehiculo vehiculoResultante = null;
        if(!linea.isEmpty()) {
            try {
                String[] datosVehiculo = linea.split(",");
                String nombre = datosVehiculo[0].trim();
                int precio = Integer.parseInt(datosVehiculo[1].trim());
                String tipoString = datosVehiculo[2].trim().toUpperCase(); // "AUTO", "MOTO", etc.
                int cantidadRuedas = Integer.parseInt(datosVehiculo[3].trim());
                int capacidadGasolina = Integer.parseInt(datosVehiculo[4].trim());
                double kilometraje = Double.parseDouble(datosVehiculo[5].trim());
                double velocidadMaxima = Double.parseDouble(datosVehiculo[6].trim());
                String marca = datosVehiculo[7].trim();
                TipoVehiculo tipo = TipoVehiculo.valueOf(tipoString);
                switch (tipo) {
                case AUTO:
                    vehiculoResultante = new Auto(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca);
                    break;
                case MOTO:
                    vehiculoResultante = new Moto(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca);
                    break;
                case EXOTICO:
                    vehiculoResultante = new Exotico(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, cantidadRuedas, marca);
                    break;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: Tipo de vehículo desconocido: " + linea);
            } catch (Exception e) {
                System.out.println("Error en el formato: " + linea);
            }
        }
        return vehiculoResultante;
    }

    /**
     * procesa la primer linea con formato CAPACIDAD, CREDITOS
     */
    private void procesarPrimeraLinea(String linea) {

        if (linea != null && !linea.isEmpty()) {
            try {
                String[] datosGaraje = linea.split(",");
                this.capacidad = Integer.parseInt(datosGaraje[0].trim());
                this.creditos = Double.parseDouble(datosGaraje[1].trim());

                this.vehiculos = new Vector<>();
                this.zonaDeEspera = new Cola<>();
            } catch (Exception e) {
                throw new ExcepcionGaraje("Error al procesar la primera línea del archivo CSV: " + linea);
            }
        }
    }
}