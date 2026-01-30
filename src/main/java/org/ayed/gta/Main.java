package org.ayed.gta;

import org.ayed.tda.lista.Lista;

public class Main {

    public static void main(String[] args) {
        System.out.println("======= GTA VI =======");

        Mapa mapa;
        mapa = new Mapa("ciudad.txt");
        mapa.agregarItemsAleatorios(5, TipoCasillero.CONGESTION);

        System.out.println("📍 Mapa cargado: " + mapa.obtenerFilas() + "x" + mapa.obtenerColumnas());
        System.out.println("🚦 Inicio: (" + mapa.obtenerFilaInicio() + "," + mapa.obtenerColInicio() + ")");
        System.out.println("🏁 Destino: (" + mapa.obtenerFilaDestino() + "," + mapa.obtenerColDestino() + ")");

        System.out.println("\n----------- Mapa -----------");
        mapa.mostrarMapa();

        GPS gps = new GPS(mapa);
        Coordenada inicio = new Coordenada(mapa.obtenerFilaInicio(), mapa.obtenerColInicio());
        Lista<String> camino = gps.obtenerCamino(inicio);

        if (camino.vacio()) {
            System.out.println("\n❌ No se encontró un camino válido.");
        } else {
            System.out.println("\n✅ CAMINO ENCONTRADO");
            System.out.println("-------------------------");

            int totalPasos = camino.tamanio();
            for (int i = 0; i < totalPasos; i++) System.out.print(camino.dato(i) + " ->");
            System.out.println("DESTINO🏁");

            System.out.println("\n---------- Camino: ---------");
            mostrarCamino(mapa, inicio, camino);
        }
    }

    private static void mostrarCamino(Mapa mapa, Coordenada inicio, Lista<String> instrucciones) {
        int filas = mapa.obtenerFilas();
        int cols = mapa.obtenerColumnas();
        String[][] matriz = new String[filas][cols];

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                TipoCasillero tipo = mapa.obtenerCasillero(i, j);
                switch (tipo) {
                    case EDIFICIO:   matriz[i][j] = " 0"; break;
                    case CONGESTION: matriz[i][j] = " #"; break;
                    case INICIO:     matriz[i][j] = " I"; break;
                    case DESTINO:    matriz[i][j] = " D"; break;
                    default:         matriz[i][j] = " ."; break;
                }
            }
        }

        int f = inicio.obtenerFila();
        int c = inicio.obtenerColumna();

        int costoCamino = 1;
        for (int i = 0; i < instrucciones.tamanio(); i++) {
            String dir = instrucciones.dato(i);

            switch (dir) {
                case "ARRIBA":    f--; break;
                case "ABAJO":     f++; break;
                case "IZQUIERDA": c--; break;
                case "DERECHA":   c++; break;
                default: System.out.println("Dirección inválida: " + dir); break;
            }

            if (!(f == mapa.obtenerFilaDestino() && c == mapa.obtenerColDestino())) {
                if (mapa.obtenerCasillero(f, c) == TipoCasillero.CONGESTION) {
                    matriz[f][c] = "*C";
                    costoCamino += 5;
                } 
                else {
                    matriz[f][c] = " *";
                    costoCamino += 1;
                } 
            }
        }

        System.out.println("\n Costo del camino: " + costoCamino);

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) System.out.print(matriz[i][j] + " ");
            System.out.println();
        }
    }
}