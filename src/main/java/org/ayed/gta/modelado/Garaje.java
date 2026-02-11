package org.ayed.gta.modelado;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.Writer;
import java.util.Scanner;

import org.ayed.gta.util.ExcepcionGaraje;
import org.ayed.gta.util.TipoVehiculo;
import org.ayed.tda.lista.Cola;
import org.ayed.tda.vector.Vector;

public class Garaje {

    private static final int CAPACIDAD_INICIAL = 5;
    private static final int CREDITOS_INICIALES = 0;
    private static final int COSTO_MEJORA = 50;
    private static final int NO_ENCONTRADO = -1;
    private static final double PORCENTAJE_VENTA = 0.6;

    private int capacidad;
    private Vector<Vehiculo> vehiculos;
    private int creditos;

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

    /**
     * Realiza la carga de combustible completa para todos los vehículos del garaje.
     * Verifica si el jugador tiene suficiente dinero para pagar el total.
     * * @param jugador El jugador que pagará la carga.
     * @throws ExcepcionGaraje Si el jugador no tiene suficiente dinero para cubrir el costo total.
     */
    public void cargaMasiva(Jugador jugador) {
        double costoCarga = 0;
        for (int i = 0; i < this.vehiculos.tamanio(); i++) {
            Vehiculo v = this.vehiculos.dato(i);
            costoCarga += (v.obtenerCapacidadGasolina() - v.obtenerGasolinaActual());
        }
        if (costoCarga > jugador.obtenerDinero()) throw new ExcepcionGaraje("No hay dinero suficiente para cargar todos los vehículos.");
        for (int i = 0; i < this.vehiculos.tamanio(); i++) this.vehiculos.dato(i).cargarTanqueCompleto();
        jugador.descontarDinero(costoCarga);
    }

    /**
     * Carga una cantidad específica de litros a un vehículo determinado.
     * Gestiona la validación del índice, el dinero del jugador y la capacidad del tanque.
     * @param indice El índice del vehículo en el garaje.
     * @param litros La cantidad de litros a cargar.
     * @param jugador El jugador que pagará la carga.
     * @throws ExcepcionGaraje Si el índice es inválido o el dinero es insuficiente.
     */
    public void cargarGasolina(int indice, double litros, Jugador jugador) {
        if (indice < 0 || indice >= vehiculos.tamanio()) throw new ExcepcionGaraje("Vehículo no encontrado.");
        if (jugador.obtenerDinero() < litros) throw new ExcepcionGaraje("No tenés suficiente dinero. Necesitás $" + litros);

        Vehiculo v = vehiculos.dato(indice);
        double cargadoRealmente = v.cargarTanque(litros);
        jugador.descontarDinero(cargadoRealmente);
    }

    /**
     * Llena el tanque de combustible de un vehículo específico al máximo.
     * Calcula los litros necesarios y delega la operación a cargarGasolina(int, double, Jugador).
     * @param indice El índice del vehículo en el garaje.
     * @param jugador El jugador que pagará la carga.
     * @throws ExcepcionGaraje Si el índice es inválido o no hay dinero suficiente.
     */
    public void cargarTanqueCompleto(int indice, Jugador jugador) {
        if (indice < 0 || indice >= vehiculos.tamanio()) throw new ExcepcionGaraje("Vehículo inválido.");
        
        Vehiculo v = this.vehiculos.dato(indice);
        double litrosNecesarios = v.obtenerCapacidadGasolina() - v.obtenerGasolinaActual();
        
        this.cargarGasolina(indice, litrosNecesarios, jugador);
    }

    /**
     * Vende un vehículo del garaje y agrega un porcentaje de su valor al dinero del jugador.
     * Elimina el vehículo de la lista.
     * @param indice El índice del vehículo a vender.
     * @param jugador El jugador que recibirá el dinero de la venta.
     * @throws ExcepcionGaraje Si el índice es inválido.
     */
    public void venderVehiculo(int indice, Jugador jugador) {
        if (indice < 0 || indice >= vehiculos.tamanio()) throw new ExcepcionGaraje("Índice de vehículo inválido.");
        
        Vehiculo v = vehiculos.dato(indice);
        double precioVenta = v.obtenerPrecio() * PORCENTAJE_VENTA;
        
        vehiculos.eliminar(indice);
        jugador.agregarDinero(precioVenta);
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
    public int getCreditos() {
        return creditos;
    }

    /**
     * Agrega un vehículo al garaje.
     * Pre: El vehículo no debe ser null.
     * Post: Se agrega el vehículo al garaje o se encola en la zona de espera si no hay espacio.
     * @param vehiculo el vehículo a agregar.
     * @throws ExcepcionGaraje si no hay espacio en el garaje.
     */
    public void agregarVehiculo(Vehiculo vehiculo) {
        if (this.vehiculos.tamanio() == this.capacidad) {
            this.zonaDeEspera.agregar(vehiculo);
            throw new ExcepcionGaraje("El garaje está lleno. El vehículo ha sido agregado a la zona de espera.");
        } else this.vehiculos.agregar(vehiculo);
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
            if (this.vehiculos.dato(i).obtenerNombre().equals(nombre)) encontrado = true;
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
     * Descuenta una cantidad de créditos del garaje.
     * * @param creditos Cantidad de créditos a descontar.
     */
    public void descontarCreditos(double creditos) {
        this.creditos -= creditos;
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

    /**
     * Mueve vehículos de la zona de espera al garaje principal si hay espacio disponible.
     */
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
            res += this.vehiculos.dato(i).obtenerPrecio();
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
     * Obtiene la cantidad de vehículos en el garaje.
     * @return la cantidad de vehículos.
     */
    public int obtenerTamanio() {
        return this.vehiculos.tamanio();
    }

    /**
     * Obtiene el vector de vehículos.
     * @return el vector de vehículos.
     */
    public Vector<Vehiculo> obtenerVehiculos() {
        return this.vehiculos;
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
     * Muestra un listado resumido de vehículos para venta.
     */
    public void listaParaVenta() {
        System.out.println("\nVehículos en el garaje:");
        for (int i = 0; i < this.vehiculos.tamanio(); i++) {
            Vehiculo v = this.vehiculos.dato(i);
            System.out.println((i + 1) + ". " + v.obtenerNombre() + " - $" + v.obtenerPrecio() +
                " (Venta: $" + (v.obtenerPrecio() * 0.6) + ")");
        }
    }

    /**
     * Exporta la información del garaje en un archivo CSV.
     * Pre: La ruta del archivo debe ser válida.
     * Post: Se crea un archivo CSV con la información del garaje y sus vehículos.
     * @param ruta la ruta del archivo CSV.
     * @throws ExcepcionGaraje si ocurre un error al escribir el archivo.
     */
    public void exportarCSV(String ruta) {
        try {
            FileWriter archivo = new FileWriter(ruta);
            exportarCSV(archivo);
            archivo.close();
        } catch (java.io.IOException e) {
            throw new ExcepcionGaraje("Error al exportar el garaje al archivo CSV.");
        }
    }

    public void exportarCSV(Writer writer) {
        try {
            writer.write("GARAJE," + this.capacidad + ", " + this.creditos + ",\n");
            for (int i = 0; i < this.vehiculos.tamanio(); i++) {
                Vehiculo v = this.vehiculos.dato(i);
                writer.write(v.infoExportar());
            }
            writer.write("EN ZONA DE ESPERA:\n");
            Cola<Vehiculo> colaAuxiliar = new Cola<>(this.zonaDeEspera);
            while (!colaAuxiliar.vacio()) {
                Vehiculo actual = colaAuxiliar.eliminar();
                writer.write(actual.infoExportar());
            }
        } catch (java.io.IOException e) {
            throw new ExcepcionGaraje("Error al exportar el garaje al archivo CSV.");
        }
    }

    /**
     * Carga un garaje a partir de un archivo CSV. El garaje debe estar previamente inicializado.
     * Pre: El archivo CSV existe y debe tener el formato correcto.
     * Post: Se carga la información del garaje y sus vehículos desde el archivo CSV.
     * @param ruta la ruta del archivo CSV.
     * @throws ExcepcionGaraje si ocurre un error al leer el archivo.
     */
    public void cargarDesdeCSV(String ruta) {
        try {
            FileReader archivo = new FileReader(ruta);
            Scanner scanner = new Scanner(archivo);
            if (scanner.hasNextLine()) {
                procesarPrimeraLinea(scanner);
            }
            boolean estaEnZonaDeEspera = false;
            while (scanner.hasNextLine()) {
                String linea = scanner.nextLine().trim();
                if (linea.startsWith("EN ZONA DE ESPERA:")) estaEnZonaDeEspera = true;
                if (!linea.isEmpty() && !linea.startsWith("EN ZONA DE ESPERA:")) {
                    Vehiculo v = crearVehiculoDesdeCSV(linea);             
                    if (v != null) {
                        if (estaEnZonaDeEspera) this.zonaDeEspera.agregar(v);
                        else this.vehiculos.agregar(v);
                    }
                }
            }
            scanner.close();
            archivo.close();
        } catch (java.io.IOException e) {
            throw new ExcepcionGaraje("Error al leer el archivo: " + ruta);
        }
    }

    private Vehiculo crearVehiculoDesdeCSV(String linea) {
        Vehiculo v = null;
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
                double gasolinaActual = (datosVehiculo.length > 8) ? Double.parseDouble(datosVehiculo[8].trim()) : 0;
                TipoVehiculo tipo = TipoVehiculo.valueOf(tipoString);
                switch (tipo) {
                case AUTO:
                    v = new Auto(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca);
                    break;
                case MOTO:
                    v = new Moto(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, marca);
                    break;
                case EXOTICO:
                    v = new Exotico(nombre, precio, capacidadGasolina, kilometraje, velocidadMaxima, cantidadRuedas, marca);
                    break;
                }
                if (v != null) {
                    v.establecerGasolinaActual(gasolinaActual);
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: Tipo de vehículo desconocido: " + linea);
            } catch (Exception e) {
                System.out.println("Error en el formato: " + linea);
            }
        }
        return v;
    }

    private void procesarPrimeraLinea(Scanner scanner) {
        String linea = "";
        boolean encontrado = false;
        
        while (scanner.hasNextLine() && !encontrado) {
            linea = scanner.nextLine().trim();
            if (linea.startsWith("GARAJE,")) encontrado = true;
        }
        
        if (!linea.isEmpty() && linea.startsWith("GARAJE,")) {
            try {
                String[] datosGaraje = linea.split(",");
                this.capacidad = Integer.parseInt(datosGaraje[1].trim());
                this.creditos = Integer.parseInt(datosGaraje[2].trim());
                this.vehiculos = new Vector<>();
            } catch (Exception e) {
                throw new ExcepcionGaraje("Error al procesar la línea del garaje: " + linea);
            }
        }
    }
}