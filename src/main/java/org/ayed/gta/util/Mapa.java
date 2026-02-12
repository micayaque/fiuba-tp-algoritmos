package org.ayed.gta.util;

import java.io.FileReader;
import java.util.Scanner;

import org.ayed.gta.medicion.BusquedaBfs;
import org.ayed.gta.medicion.ResultadoBusqueda;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;

import java.util.Random;

public class Mapa {
    private TipoCasillero[][] mapa;
    
    private int filas;
    private int columnas;
    
    private int filaInicio, colInicio;
    private int filaDestino, colDestino;
    private final Random random;

    /**
     * Crea un mapa cargando su estructura básica desde un archivo.
     * @param rutaArchivo Ruta del archivo de texto con la matriz del mapa.
     */
    public Mapa(String rutaArchivo) {
        this.random = new Random();
        cargarMapa(rutaArchivo);
        this.establecerInicioDestino();
    }

    /**
     * Crea un mapa con una semilla específica para generación aleatoria.
     * @param rutaArchivo Ruta del archivo de mapa.
     * @param semilla Semilla para el generador de números aleatorios.
     */
    public Mapa(String rutaArchivo, long semilla) {
        this.random = new Random(semilla);
        cargarMapa(rutaArchivo);
        this.establecerInicioDestino();
    }

    /**
     * Lee el archivo de texto y construye la matriz de casilleros.
     * Formato esperado:
     * - Línea 1: filas columnas
     * - Siguientes líneas: matriz de 0s (Edificio) y 1s (Calle).
     * @param ruta Ruta del archivo.
     */
    private void cargarMapa(String ruta) {
        try {
            FileReader archivo = new FileReader(ruta);
            Scanner scanner = new Scanner(archivo);

            if (scanner.hasNextLine()) {
                this.filas = scanner.nextInt();
                this.columnas = scanner.nextInt();
                
                this.mapa  = new TipoCasillero[this.filas][this.columnas];
            }

            int filaActual = 0;
            while (scanner.hasNextLine() && filaActual < this.filas) {
                for(int i = 0; i < this.columnas; i++) {
                    int casillero = scanner.nextInt();
                    this.mapa[filaActual][i] = casillero == 0 ? TipoCasillero.EDIFICIO : TipoCasillero.CALLE;
                }
                filaActual++;
            }
            scanner.close();
            archivo.close();
        } catch (Exception e) {
            throw new RuntimeException("Error al cargar el mapa: " + e.getMessage());
        }
    }

    /**
     * Verifica si el mapa actual tiene un camino válido entre inicio y destino.
     * Utiliza un grafo y búsqueda BFS internamente.
     * @return true si es jugable.
     */
    public boolean existeCamino() {
        GrafoMapa modeloMapa = new GrafoMapa(this);
        int capacidad = modeloMapa.obtenerVertices().tamanio() + 5; 
        
        BusquedaBfs algoritmo = new BusquedaBfs();
        ResultadoBusqueda resultado = algoritmo.bfs(modeloMapa.obtenerGrafo(), modeloMapa.obtenerOrigen(), modeloMapa.obtenerDestino(), capacidad);
        return resultado.encontrado();
    }

    /**
     * Obtiene el tipo de terreno en una coordenada específica.
     * @param fila Fila consultada.
     * @param col Columna consultada.
     * @return El TipoCasillero en esa posición, o EDIFICIO si está fuera de rango.
     */
    public TipoCasillero obtenerCasillero(int fila, int col) {
        TipoCasillero res = TipoCasillero.EDIFICIO;
        if (fila >= 0 && fila < this.filas && col >= 0 && col < this.columnas) {
            res = mapa[fila][col];
        }
        return res;
    }

    /**
     * Selecciona aleatoriamente puntos de inicio y destino válidos (sobre calles).
     * Asegura que el inicio y el destino no sean la misma celda.
     */
    public void establecerInicioDestino() {
        do {
            this.filaInicio = random.nextInt(this.filas);
            this.colInicio  = random.nextInt(this.columnas);
        } while (this.mapa[filaInicio][colInicio] != TipoCasillero.CALLE);
        do {
            this.filaDestino = random.nextInt(this.filas);
            this.colDestino  = random.nextInt(this.columnas);
        } while (this.mapa[filaDestino][colDestino] != TipoCasillero.CALLE 
            || (filaDestino == filaInicio && colDestino == colInicio));

        this.mapa[filaInicio][colInicio] = TipoCasillero.INICIO;
        this.mapa[filaDestino][colDestino] = TipoCasillero.DESTINO;
    }

    /**
     * Restaura el mapa a su estado base (Calles y Edificios), limpiando items anteriores.
     */
    public void inicializarMapa() {
        for (int i = 0; i < this.filas; i++) {
            for (int j = 0; j < this.columnas; j++) {
                if (this.mapa[i][j] != TipoCasillero.EDIFICIO) {
                    this.mapa[i][j] = TipoCasillero.CALLE;
                }
            }
        }   
    }

    /**
     * Genera un entorno de juego válido.
     * Encapsula el bucle de "intentar hasta que sea jugable".
     */
    public void generarMapaValido() {
        do {
            this.inicializarMapa();
            this.establecerInicioDestino();
        } while (!this.existeCamino());
    }

    /**
     * Agrega elementos (Congestiones o Recompensas) en lugares vacíos aleatorios.
     * @param cantidad Cuántos elementos intentar agregar.
     * @param tipoItem El tipo de elemento a agregar (CONGESTION o RECOMPENSA).
     */
    public void agregarItemsAleatorios(int cantidad, TipoCasillero tipoItem) {
        int itemsColocados = 0;
        
        // Seguridad: Si intentamos demasiadas veces y no hay lugar, paramos para no colgar el programa.
        int intentos = 0;
        int maxIntentos = filas * columnas * 5; 

        while (itemsColocados < cantidad && intentos < maxIntentos) {
            int f = this.random.nextInt(this.filas);
            int c = this.random.nextInt(this.columnas);

            if (this.mapa[f][c] == TipoCasillero.CALLE) {
                this.mapa[f][c] = tipoItem;
                itemsColocados++;
            }
            intentos++;
        }
    }

    /**
     * Imprime el estado visual del mapa en la consola.
     * Renderiza jugador, destino, obstáculos y la ruta sugerida por el GPS.
     * * @param posJugador Coordenada actual del jugador.
     * @param caminoGPS Lista de direcciones ("ARRIBA", etc.) que forman la ruta óptima.
     */
    public void imprimirMapa(Coordenada posJugador, Lista<String> caminoGPS) {
        int filas = this.obtenerFilas();
        int cols = this.obtenerColumnas();
        boolean[][] esCaminoGPS = new boolean[filas][cols];

        int fGps = posJugador.obtenerFila();
        int cGps = posJugador.obtenerColumna();
        Iterador<String> it = caminoGPS.iterador();
        while (it.haySiguiente()) {
            String paso = it.dato();
            switch (paso) {
                case "ARRIBA": fGps--; break;
                case "ABAJO": fGps++; break;
                case "IZQUIERDA": cGps--; break;
                case "DERECHA": cGps++; break;
            }
            if (fGps >= 0 && fGps < filas && cGps >= 0 && cGps < cols) esCaminoGPS[fGps][cGps] = true;
            it.siguiente();
        }

        System.out.println("\n--------------------------------");
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                if (i == posJugador.obtenerFila() && j == posJugador.obtenerColumna()) System.out.print(" 🚘 ");
                else if (i == this.obtenerFilaDestino() && j == this.obtenerColDestino()) System.out.print(" 🏁 ");
                else if (this.obtenerCasillero(i, j) == TipoCasillero.INICIO) System.out.print(" 🚩 ");
                else if (this.obtenerCasillero(i, j) == TipoCasillero.EDIFICIO) System.out.print(" ⬛ ");
                else if (this.obtenerCasillero(i, j) == TipoCasillero.CONGESTION) System.out.print(" 🟥 ");
                else if (this.obtenerCasillero(i, j) == TipoCasillero.RECOMPENSA) System.out.print(" 🟣 ");
                else if (esCaminoGPS[i][j]) System.out.print(" 🟨 ");
                else System.out.print(" ⬜ ");
            }
            System.out.println();
        }
    }

    /**
     * @return Cantidad de filas del mapa.
     */
    public int obtenerFilas() { 
        return this.filas; 
    }
    
    /**
     * @return Cantidad de columnas del mapa.
     */
    public int obtenerColumnas() { 
        return this.columnas; 
    }
    
    /**
     * @return Fila de la posición inicial.
     */
    public int obtenerFilaInicio() { 
        return this.filaInicio; 
    }
    
    /**
     * @return Columna de la posición inicial.
     */
    public int obtenerColInicio() { 
        return this.colInicio; 
    }
    
    /**
     * @return Fila de la posición de destino.
     */
    public int obtenerFilaDestino() { 
        return this.filaDestino; 
    }

    /**
     * @return Columna de la posición de destino.
     */
    public int obtenerColDestino() { 
        return this.colDestino; 
    }

    /**
     * Cambia el tipo de un casillero en una coordenada específica.
     * Se usa para eliminar recompensas recogidas o alterar el mapa dinámicamente.
     * * @param fila Fila del casillero a modificar.
     * @param col Columna del casillero a modificar.
     * @param tipo El nuevo valor del casillero.
     */
    public void establecerCasillero(int fila, int col, TipoCasillero tipo) {
        if (fila >= 0 && fila < this.filas && col >= 0 && col < this.columnas) this.mapa[fila][col] = tipo;

        if (tipo == TipoCasillero.INICIO) {
                this.filaInicio = fila;
                this.colInicio = col;
            } else if (tipo == TipoCasillero.DESTINO) {
                this.filaDestino = fila;
                this.colDestino = col;
            }
    }
}