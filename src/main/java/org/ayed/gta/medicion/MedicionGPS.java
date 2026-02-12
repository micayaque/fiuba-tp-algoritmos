package org.ayed.gta.medicion;

import java.io.FileWriter;
import java.io.IOException;
import org.ayed.gta.util.Coordenada;
import org.ayed.gta.util.GrafoMapa;
import org.ayed.gta.util.HeuristicaManhattan;
import org.ayed.gta.util.Mapa;
import org.ayed.tda.grafo.Heuristica;

public class MedicionGPS {
    private static final int EJECUCIONES = 50;
    private static final long SEMILLA = 12345L;
    private static final String RUTA_CSV = "doc/resultados_medicion.csv";
    private static final String[] RUTAS_MAPAS = {
            "mapas/ciudad_20.txt",
            "mapas/ciudad_40.txt",
            "mapas/ciudad_60.txt",
            "mapas/ciudad_80.txt"
    };

    public static void main(String[] args) {
        Heuristica<Coordenada> heuristica = new HeuristicaManhattan();

        try (FileWriter writer = new FileWriter(RUTA_CSV)) {
            writer.write("mapa,filas,columnas,corrida,algoritmo,tiempo_ms,expansiones,relajaciones,encontrado,distancia\n");

            for (int mapaIndex = 0; mapaIndex < RUTAS_MAPAS.length; mapaIndex++) {
                String rutaMapa = RUTAS_MAPAS[mapaIndex];
                for (int corrida = 1; corrida <= EJECUCIONES; corrida++) {
                    long semilla = SEMILLA + corrida + (mapaIndex * 10_000L);
                    Mapa mapa = new Mapa(rutaMapa, semilla);
                    mapa.generarMapaValido();
                    GrafoMapa modeloMapa = new GrafoMapa(mapa);
                    int filasMapa = mapa.obtenerFilas();
                    int columnasMapa = mapa.obtenerColumnas();

                    int capacidad = modeloMapa.obtenerVertices().tamanio() + 5;
                    ResultadoBusqueda aEstrella = new BusquedaAEstrella().aEstrella(modeloMapa.obtenerGrafo(), modeloMapa.obtenerOrigen(), modeloMapa.obtenerDestino(), capacidad, heuristica);
                    ResultadoBusqueda dijkstra = new BusquedaDijkstra().dijkstra(modeloMapa.obtenerGrafo(), modeloMapa.obtenerOrigen(), modeloMapa.obtenerDestino(), capacidad);
                    ResultadoBusqueda bfs = new BusquedaBfs().bfs(modeloMapa.obtenerGrafo(), modeloMapa.obtenerOrigen(), modeloMapa.obtenerDestino(), capacidad);

                    escribirFila(writer, rutaMapa, filasMapa, columnasMapa, corrida, "A*", aEstrella);
                    escribirFila(writer, rutaMapa, filasMapa, columnasMapa, corrida, "Dijkstra", dijkstra);
                    escribirFila(writer, rutaMapa, filasMapa, columnasMapa, corrida, "BFS", bfs);
                }
            }
        } catch (IOException e) {
            System.out.println("Error al escribir CSV: " + e.getMessage());
        }
    }

    private static void escribirFila(FileWriter writer, String mapa, int filas, int columnas, int corrida, String algoritmo,
                                     ResultadoBusqueda resultado) throws IOException {
        double tiempoMs = resultado.obtenerTiempoNs() / 1_000_000.0;
        writer.write(mapa + "," + filas + "," + columnas + "," + corrida + "," + algoritmo + "," + tiempoMs + "," + resultado.obtenerVerticesProcesados() + "," + resultado.obtenerRelajaciones() + "," + resultado.encontrado() + "," + resultado.obtenerDistancia() + "\n");
    }
}
