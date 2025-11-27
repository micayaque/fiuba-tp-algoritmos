package org.ayed.gta;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Juego {
    private final static int DINERO_INICIAL = 3000;
    private String nombreJugador;
    private int dinero;
    private int diaActual;
    private Garaje garaje;

    /**
     * Crea una nueva instancia del juego para un jugador , inicia el dinero con un valor por defecto y el dia en 1. crea un garage para este jugador
     * @param nombreJugador el nombre del usuario, tambien se usara para el nombre del archivo
     */
    public Juego(String nombreJugador) {
        this.nombreJugador = nombreJugador;
        this.dinero = DINERO_INICIAL;
        this.diaActual = 1;
        this.garaje = new Garaje();
    }

    /**
     * Calculo los costos de mantenimiento del garage y los descuentos del dinero del jugador del dia
     * verifica la condicion si el jugador tiene dinero para seguir jugando
     * finalmente se actualiza el dinero y se incrementa el dia
     */
    public void avanzarDia(){
        int costoMantenimiento = garaje.obtenerCostoMantenimiento();
        System.out.println("Final del dia, costo de mantenimiento: $" + costoMantenimiento);
        this.dinero -= costoMantenimiento;
        if (this.dinero <= 0) {
            throw new RuntimeException("GAME OVER, Te quedaste sin dinero");
        }
        this.diaActual++;
        System.out.println("Iniciando dia " + this.diaActual + " Dinero actual: " + this.dinero);

    }

    /**
     * guarda el estado completo del juego y del garaje en un archivo CSV
     */
    public void guardarPartida() {
        String nombreArchivo = "partida_" + this.nombreJugador + ".csv";
        try (FileWriter writer = new FileWriter(nombreArchivo)) {
            writer.write("ESTADO_JUEGO\n");
            //Formato: Nombre, Dinero, Dia
            writer.write(this.nombreJugador + "," + this.dinero + "," + this.diaActual + "\n");
            writer.write("DATOS_GARAJE\n");
            // Garaje hace la generación de sus datos
            writer.write(garaje.generarDataParaGuardado());
            System.out.println("Partida guardada exitosamente en: " + nombreArchivo);
        } catch (IOException e) {
            System.err.println("Error al guardar la partida: " + e.getMessage());
        }
    }

    /**
     * Carga una partida existente buscando el archivo por nombre del jugador.
     */
    public void cargarPartida() {
        String nombreArchivo = "partida_" + this.nombreJugador + ".csv";
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            System.out.println("No se encontró partida guardada para: " + nombreJugador);
            return;
        }
        try (Scanner scanner = new Scanner(archivo)) {
            boolean continuarLeyendo = true;
            while (scanner.hasNextLine() && continuarLeyendo) {
                String linea = scanner.nextLine().trim();
                if (linea.equals("ESTADO_JUEGO")) {
                    // muestro los primeros datos del juego
                    if (scanner.hasNextLine()) {
                        String datosJuego = scanner.nextLine();
                        String[] partes = datosJuego.split(",");
                        this.dinero = Integer.parseInt(partes[1].trim());
                        this.diaActual = Integer.parseInt(partes[2].trim());
                        System.out.println("Progreso recuperado: Día " + diaActual + ", $" + dinero);
                    }
                }
                else if (linea.equals("DATOS_GARAJE")) {
                    // Garaje se encarga de sus datos
                    garaje.restaurarEstado(scanner);
                    System.out.println("Vehículos del garaje restaurados correctamente.");
                    continuarLeyendo = false;
                }
            }
        } catch (Exception e) {
            System.err.println("Error al cargar la partida: " + e.getMessage());
        }
    }

    //getters que podrian ser necesarios
    public Garaje getGaraje() { return garaje; }
    public int getDinero() { return dinero; }
    public int getDiaActual() { return diaActual; }
}
