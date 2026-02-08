package org.ayed.gta.util;

import java.io.FileReader;
import java.util.Scanner;
import java.util.Random;

public class Mapa {
    private TipoCasillero[][] mapa;
    
    private int filas;
    private int columnas;
    
    private int filaInicio, colInicio;
    private int filaDestino, colDestino;
    private final Random random;

    public Mapa(String rutaArchivo) {
        this.random = new Random();
        cargarMapa(rutaArchivo);
        this.establecerInicioDestino();
    }

    public Mapa(String rutaArchivo, long semilla) {
        this.random = new Random(semilla);
        cargarMapa(rutaArchivo);
        this.establecerInicioDestino();
    }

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

    public TipoCasillero obtenerCasillero(int fila, int col) {
        TipoCasillero res = TipoCasillero.EDIFICIO;
        if (fila >= 0 && fila < this.filas && col >= 0 && col < this.columnas) {
            res = mapa[fila][col];
        }
        return res;
    }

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

    public void inicializarMapa() {
        for (int i = 0; i < this.filas; i++) {
            for (int j = 0; j < this.columnas; j++) {
                if (this.mapa[i][j] != TipoCasillero.EDIFICIO) {
                    this.mapa[i][j] = TipoCasillero.CALLE;
                }
            }
        }   
    }

    public void mostrarMapa() {
        for (int i = 0; i < this.filas; i++) {
            for (int j = 0; j < this.columnas; j++) {
                switch (this.mapa[i][j]) {
                    case EDIFICIO: 
                        System.out.print(" X ");
                        break;
                    case CALLE: 
                        System.out.print(" + ");
                        break;
                    case INICIO: 
                        System.out.print(" I ");
                        break;
                    case DESTINO: 
                        System.out.print(" D ");
                        break;
                    case CONGESTION: 
                        System.out.print(" C ");
                        break;
                    case RECOMPENSA: 
                        System.out.print(" $ ");
                        break;
                }
            }
            System.out.println();
        }
    }

    /**
     * Agrega elementos (Congestiones o Recompensas) en lugares vacíos aleatorios.
     * @param cantidad Cuántos elementos intentar agregar.
     * @param tipoItem El tipo de elemento a agregar (CONGESTION o RECOMPENSA).
     */
    public void agregarItemsAleatorios(int cantidad, TipoCasillero tipoItem) {
        Random random = new Random();
        int itemsColocados = 0;
        
        // Seguridad: Si intentamos demasiadas veces y no hay lugar, paramos para no colgar el programa.
        int intentos = 0;
        int maxIntentos = filas * columnas * 5; 

        while (itemsColocados < cantidad && intentos < maxIntentos) {
            int f = random.nextInt(this.filas);
            int c = random.nextInt(this.columnas);

            // Solo colocamos si es una CALLE pura (no pisamos Inicio, Destino ni Edificios u otros items)
            if (this.mapa[f][c] == TipoCasillero.CALLE) {
                this.mapa[f][c] = tipoItem;
                itemsColocados++;
            }
            intentos++;
        }
    }

    public int obtenerFilas() { 
        return this.filas; 
    }
    
    public int obtenerColumnas() { 
        return this.columnas; 
    }
    
    public int obtenerFilaInicio() { 
        return this.filaInicio; 
    }
    
    public int obtenerColInicio() { 
        return this.colInicio; 
    }
    
    public int obtenerFilaDestino() { 
        return this.filaDestino; 
    }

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
        if (fila >= 0 && fila < this.filas && col >= 0 && col < this.columnas) {
            this.mapa[fila][col] = tipo;
        }
    }
}