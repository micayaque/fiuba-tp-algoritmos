package org.ayed.gta.partida;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.Scanner;

import org.ayed.gta.modelado.Jugador;

public class PersistenciaPartida {

    /**
     * Guarda el estado actual del jugador en un archivo CSV.
     * @param jugador El jugador cuyos datos se van a guardar.
     */
    public void guardarPartida(Jugador jugador) {
        String nombreArchivo = jugador.obtenerNombre() + ".csv";
        try (FileWriter writer = new FileWriter(nombreArchivo)) {
            writer.write("DIA," + jugador.obtenerDiaActual() + "\n");
            writer.write("DINERO," + jugador.obtenerDinero() + "\n");
            jugador.guardarDatosVehiculos(writer);
            System.out.println("✅ Partida guardada en " + nombreArchivo);
        } catch (Exception e) {
            System.out.println("❌ Error al guardar la partida: " + e.getMessage());
        }
    }

    /**
     * Carga el estado del jugador desde un archivo CSV.
     * Lee secuencialmente el dinero y el día, y luego delega la carga de vehículos.
     * * @param jugador El objeto jugador donde se volcarán los datos.
     * @param rutaArchivo La ruta del archivo a leer.
     */
    public void cargarPartida(Jugador jugador, String rutaArchivo) {
        try (FileReader archivo = new FileReader(rutaArchivo);
             Scanner scanner = new Scanner(archivo)) {
            
            boolean encontradoGaraje = false;
            while (scanner.hasNextLine() && !encontradoGaraje) {
                String linea = scanner.nextLine().trim();
                
                if (linea.startsWith("DIA,")) {
                    int dia = Integer.parseInt(linea.substring(4));
                    jugador.establecerDiaActual(dia);
                } else if (linea.startsWith("DINERO,")) {
                    double dinero = Double.parseDouble(linea.substring(7));
                    jugador.establecerDinero(dinero);
                } else if (linea.startsWith("GARAJE,")) encontradoGaraje = true;
            }
            scanner.close();
            jugador.cargarDatosVehiculos(rutaArchivo);
            System.out.println("✅ Partida cargada exitosamente.");
        } catch (Exception e) {
            System.out.println("❌ Error al cargar partida: " + e.getMessage());
        }
    }

    public void eliminarPartidaGuardada(Jugador jugador) {
        String nombre = jugador != null ? jugador.obtenerNombre() : null;
        if (nombre != null && !nombre.isEmpty()) {
            File archivoCsv = new File(nombre + ".csv");
            if (archivoCsv.exists()) {
                if (archivoCsv.delete()) System.out.println("🗑️ Partida eliminada. Debes iniciar una nueva.");
                else System.out.println("⚠ No se pudo eliminar el archivo de partida: " + archivoCsv.getName());
            }
        }
    }
}