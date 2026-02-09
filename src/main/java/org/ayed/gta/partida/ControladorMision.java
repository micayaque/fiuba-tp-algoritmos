package org.ayed.gta.partida;

import org.ayed.gta.medicion.BusquedaBfs;
import org.ayed.gta.medicion.ResultadoBusqueda;
import org.ayed.gta.modelado.Exotico;
import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.gta.util.Coordenada;
import org.ayed.gta.util.Dificultad;
import org.ayed.gta.util.ExcepcionGaraje;
import org.ayed.gta.util.GrafoMapa;
import org.ayed.gta.util.GPS;
import org.ayed.gta.util.Mapa;
import org.ayed.gta.util.TipoCasillero;
import org.ayed.gta.util.TipoVehiculo;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.vector.Vector;

import java.util.Scanner;

public class ControladorMision {
    private final Scanner scanner;
    private Mapa mapaActual;
    private GPS gps;
    private int creditosRecompensaPendiente;
    private boolean exoticoPendiente;
    private static final int CREDITOS_POR_RECOMPENSA = 5;
    private static final double PROBABILIDAD_EXOTICO = 0.01;

    public ControladorMision(Scanner scanner) {
        this.scanner = scanner;
    }

    public boolean procesarDiaDeMision(Jugador jugador) {
        Dificultad dificultad = seleccionarDificultad();
        boolean resultado = false;
        if (dificultad != null) {
            Vehiculo vehiculo = seleccionarVehiculoParaMision(jugador, dificultad);
            if (vehiculo != null) {
                if (vehiculo.obtenerGasolinaActual() <= 0) { System.out.println("❌ El vehículo no tiene gasolina. Debes cargar combustible para iniciar una misión.");
                } else {
                    prepararMapa(dificultad);
                    boolean victoria = jugarMision(dificultad, vehiculo, jugador);

                    if (victoria) {
                        System.out.println("\n🎉 ¡MISIÓN EXITOSA!");
                        double plata = dificultad.obtenerRecompensaDinero();
                        int creditos = dificultad.obtenerRecompensaCreditos();
                        jugador.recibirRecompensa(plata, creditos);
                        System.out.println("Ganaste $" + plata + " y " + creditos + " créditos.");
                        aplicarRecompensasExtra(jugador);
                    } else {
                        System.out.println("\n❌ MISIÓN FALLIDA.");
                        limpiarRecompensasExtra();
                    }
                    resultado = true;
                }
            }
        }
        return resultado;
    }

    private Dificultad seleccionarDificultad() {
        Dificultad dificultad = null;
        boolean cancelar = false;
        while (dificultad == null) {
            System.out.println("\nSELECCIONE LA DIFICULTAD:");
            System.out.println("1. FÁCIL (1000s, $1000, 10 créditos)");
            System.out.println("2. MODERADA (500s, $2500, 20 créditos)");
            System.out.println("3. DIFÍCIL (250s, $7500, 50 créditos, Vehículo restringido)");
            System.out.print("Ingrese opción (0 para cancelar la misión): ");
            int opcion = leerOpcionDificultad();
            if (opcion == 0) {
                cancelar = true;
                break;
            }
            if (opcion == 2) dificultad = Dificultad.MODERADA;
            else if (opcion == 3) dificultad = Dificultad.DIFICIL;
            else if (opcion == 1) dificultad = Dificultad.FACIL;
        }
        if (cancelar) {
            System.out.println("⚠ Misión cancelada.");
            dificultad = null;
        }
        return dificultad;
    }

    private Vehiculo seleccionarVehiculoParaMision(Jugador jugador, Dificultad dificultad) {
        Vector<Vehiculo> vehiculosGaraje = jugador.obtenerGaraje().obtenerVehiculos();
        Lista<Vehiculo> aptos = new Lista<>();
        TipoVehiculo restriccion = null;

        if (dificultad == Dificultad.DIFICIL) {
            restriccion = TipoVehiculo.values()[(int) (Math.random() * TipoVehiculo.values().length)];
            System.out.println("⚠ RESTRICCIÓN: Solo se permiten vehículos de tipo " + restriccion);
        }

        for (int i = 0; i < vehiculosGaraje.tamanio(); i++) {
            Vehiculo v = vehiculosGaraje.dato(i);
            if (restriccion == null || v.obtenerTipo() == restriccion) aptos.agregar(v);
        }

        Vehiculo elegido = null;
        if (aptos.vacio()) {
            System.out.println("❌ No tenés vehículos aptos para esta misión.");
        } else {
            boolean seleccionValida = false;
            while (!seleccionValida) {
                System.out.println("Vehículos disponibles:");
                mostrarListaVehiculos(aptos);
                System.out.print("Elija un vehículo (0 para cancelar la misión): ");
                int opcion = leerOpcionVehiculo();
                int index = opcion - 1;

                boolean cancelar = opcion == 0;

                if (cancelar) {
                    System.out.println("⚠ Misión cancelada.");
                    seleccionValida = true;
                    elegido = null;
                } else if (index >= 0 && index < aptos.tamanio()) {
                    elegido = aptos.dato(index);
                    System.out.println("Gasolina disponible: " + elegido.obtenerGasolinaActual() + " L");
                    seleccionValida = true;
                } else System.out.println("Selección inválida.");
            }
        }
        return elegido;
    }

    private void prepararMapa(Dificultad dif) {
        this.mapaActual = new Mapa("mapas/ciudad.txt");
        asegurarCaminoEnMapa();
        this.mapaActual.agregarItemsAleatorios(dif.obtenerCantidadCongestiones(), TipoCasillero.CONGESTION);
        this.mapaActual.agregarItemsAleatorios(dif.obtenerCantidadRecompensas(), TipoCasillero.RECOMPENSA);
        this.gps = new GPS(this.mapaActual);
    }

    private void asegurarCaminoEnMapa() {
        while (!existeCamino()) {
            this.mapaActual.inicializarMapa();
            this.mapaActual.establecerInicioDestino();
        }
    }

    private boolean existeCamino() {
        GrafoMapa modeloMapa = new GrafoMapa(this.mapaActual);
        int capacidad = modeloMapa.obtenerVertices().tamanio() + 5;
        ResultadoBusqueda resultado = new BusquedaBfs().bfs(modeloMapa.obtenerGrafo(), modeloMapa.obtenerOrigen(), modeloMapa.obtenerDestino(), capacidad);
        return resultado.encontrado();
    }

    private boolean jugarMision(Dificultad dificultad, Vehiculo vehiculo, Jugador jugador) {
        prepararRecompensasExtra();
        double tiempoRestante = dificultad.obtenerTiempoLimite();
        Coordenada posActual = new Coordenada(mapaActual.obtenerFilaInicio(), mapaActual.obtenerColInicio());
        Coordenada destino = new Coordenada(mapaActual.obtenerFilaDestino(), mapaActual.obtenerColDestino());

        boolean enMision = true;
        boolean exito = false;

        System.out.println("\n🏁 CONDUCÍ HACIA EL DESTINO 🏁");

        while (enMision) {
            Lista<String> ruta = gps.obtenerCamino(posActual);
            renderizarJuego(mapaActual, posActual, ruta);

            System.out.printf("🏎️ %s | ⛽ %.1f L | 🛣️ %.1f km | ⏳ %.1f s\n",
                    vehiculo.obtenerMarca(), vehiculo.obtenerGasolinaActual(), vehiculo.obtenerKilometraje(), tiempoRestante);

            System.out.print("Movimiento (WASD)/C para cancelar la misión: ");
            String input = scanner.nextLine().trim().toUpperCase();

            int dF = 0, dC = 0;
            boolean movimientoValido = true;
            switch (input) {
                case "C":
                    System.out.println("⚠ Misión cancelada.");
                    enMision = false;
                    movimientoValido = false;
                    break;
                case "W":
                    dF = -1;
                    break;
                case "S":
                    dF = 1;
                    break;
                case "A":
                    dC = -1;
                    break;
                case "D":
                    dC = 1;
                    break;
                default:
                    System.out.println("Tecla inválida");
                    movimientoValido = false;
                    break;
            }

            if (movimientoValido) {
                int nF = posActual.obtenerFila() + dF;
                int nC = posActual.obtenerColumna() + dC;

                TipoCasillero terreno = mapaActual.obtenerCasillero(nF, nC);
                if (terreno == TipoCasillero.EDIFICIO) {
                    System.out.println("💥 ¡Chocaste contra un edificio!");
                } else {
                    posActual = new Coordenada(nF, nC);

                    double gasolinaActual = vehiculo.obtenerGasolinaActual();
                    vehiculo.establecerGasolinaActual(gasolinaActual - 1.0);
                    vehiculo.agregarKilometros(1.0);

                    double factorCongestion = (terreno == TipoCasillero.CONGESTION) ? 5.0 : 1.0;
                    double velocidad = vehiculo.obtenerVelocidadMaxima();
                    double tiempoGastado = factorCongestion / velocidad;
                    tiempoRestante -= tiempoGastado;

                    if (terreno == TipoCasillero.RECOMPENSA) {
                        registrarRecompensaExtra();
                        mapaActual.establecerCasillero(nF, nC, TipoCasillero.CALLE);
                    }

                    if (posActual.equals(destino)) {
                        enMision = false;
                        exito = true;
                    } else if (vehiculo.obtenerGasolinaActual() <= 0) {
                        System.out.println("⛔ Sin gasolina.");
                        enMision = false;
                    } else if (tiempoRestante <= 0) {
                        System.out.println("⛔ Se acabó el tiempo.");
                        enMision = false;
                    }
                }
            }
        }
        return exito;
    }

    private void prepararRecompensasExtra() {
        this.creditosRecompensaPendiente = 0;
        this.exoticoPendiente = false;
    }

    private void registrarRecompensaExtra() {
        this.creditosRecompensaPendiente += CREDITOS_POR_RECOMPENSA;
        System.out.println("✨ Recompensa recogida (" + CREDITOS_POR_RECOMPENSA + " créditos). Se entregará si completas la misión.");
        if (!this.exoticoPendiente && Math.random() < PROBABILIDAD_EXOTICO) this.exoticoPendiente = true;
    }

    private void aplicarRecompensasExtra(Jugador jugador) {
        if (this.creditosRecompensaPendiente > 0) {
            jugador.recibirRecompensa(0, this.creditosRecompensaPendiente);
            System.out.println("Créditos extra obtenidos: " + this.creditosRecompensaPendiente);
        }
        if (this.exoticoPendiente) {
            System.out.println("🎁 ¡INCREÍBLE! Encontraste un vehículo EXÓTICO.");
            Exotico premio = new Exotico("V12 Beast", 50000, 60, 0, 300, 4, "Lamborghini");
            try {
                jugador.agregarVehiculo(premio);
            } catch (ExcepcionGaraje e) {
                System.out.println("⚠ " + e.getMessage());
            }
        }
        limpiarRecompensasExtra();
    }

    private void limpiarRecompensasExtra() {
        this.creditosRecompensaPendiente = 0;
        this.exoticoPendiente = false;
    }

    private void mostrarListaVehiculos(Lista<Vehiculo> lista) {
        Iterador<Vehiculo> it = lista.iterador();
        int i = 1;
        while (it.haySiguiente()) {
            Vehiculo v = it.dato();
            System.out.println(i + ". " + v.obtenerMarca() + " (" + v.obtenerNombre() + ") - " + v.obtenerTipo() + " - $" + v.obtenerPrecio());
            it.siguiente();
            i++;
        }
    }

    private void renderizarJuego(Mapa mapa, Coordenada posJugador, Lista<String> caminoGPS) {
        int filas = mapa.obtenerFilas();
        int cols = mapa.obtenerColumnas();

        boolean[][] esCaminoGPS = new boolean[filas][cols];
        int fGps = posJugador.obtenerFila();
        int cGps = posJugador.obtenerColumna();

        for (int i = 0; i < caminoGPS.tamanio(); i++) {
            String paso = caminoGPS.dato(i);
                switch (paso) {
                    case "ARRIBA":
                        fGps--;
                        break;
                    case "ABAJO":
                        fGps++;
                        break;
                    case "IZQUIERDA":
                        cGps--;
                        break;
                    case "DERECHA":
                        cGps++;
                        break;
                    default:
                        break;
                }
            if (fGps >= 0 && fGps < filas && cGps >= 0 && cGps < cols) esCaminoGPS[fGps][cGps] = true;
        }
        System.out.println("\n--------------------------------");
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < cols; j++) {
                if (i == posJugador.obtenerFila() && j == posJugador.obtenerColumna()) System.out.print(" 🚘 ");
                else if (i == mapa.obtenerFilaDestino() && j == mapa.obtenerColDestino()) System.out.print(" 🏁 ");
                else if (mapa.obtenerCasillero(i, j) == TipoCasillero.INICIO) System.out.print(" 🚩 ");
                else if (mapa.obtenerCasillero(i, j) == TipoCasillero.EDIFICIO) System.out.print(" ⬛ ");
                else if (esCaminoGPS[i][j]) System.out.print(" 🟨 ");
                else if (mapa.obtenerCasillero(i, j) == TipoCasillero.CONGESTION) System.out.print(" 🟥 ");
                else if (mapa.obtenerCasillero(i, j) == TipoCasillero.RECOMPENSA) System.out.print(" 🟣 ");
                else System.out.print(" ⬜ ");
            }
            System.out.println();
        }
    }

    private int leerOpcionDificultad() {
        String entrada = scanner.nextLine().trim();
        int opcion = -1;
        try {
            int num = Integer.parseInt(entrada);
            if (num >= 0 && num <= 3) opcion = num;
            else System.out.println("❌ Opción inválida. Ingrese un número entre 0 y 3.");
        } catch (NumberFormatException e) {
            System.out.println("❌ Opción inválida. Ingrese un número.");
        }
        return opcion;
    }

    private int leerOpcionVehiculo() {
        String entrada = scanner.nextLine().trim();
        int opcion = -1;
        try {
            opcion = Integer.parseInt(entrada);
            if (opcion < 0) {
                System.out.println("❌ Opción inválida. Ingrese un número mayor o igual a 0.");
                opcion = -1;
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Opción inválida. Ingrese un número.");
        }
        return opcion;
    }
}