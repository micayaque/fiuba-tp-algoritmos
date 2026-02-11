package org.ayed.gta;

import java.util.Scanner;

import org.ayed.gta.interfaz.MenuConcesionario;
import org.ayed.gta.interfaz.MenuGaraje;
import org.ayed.gta.modelado.Concesionario;
import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.partida.ControladorMision;
import org.ayed.gta.partida.PersistenciaPartida;
import org.ayed.gta.util.ExcepcionJugador;

import java.io.File;

public class Juego {
    private Jugador jugador;
    private final Scanner scanner;
    private final Concesionario concesionario;
    private final MenuConcesionario menuConcesionario;
    private final MenuGaraje menuGaraje;
    private final ControladorMision controladorMision;
    private final PersistenciaPartida persistenciaPartida;

    public Juego() {
        this.scanner = new Scanner(System.in);
        this.concesionario = new Concesionario();
        this.menuConcesionario = new MenuConcesionario(this.scanner, this.concesionario);
        this.menuGaraje = new MenuGaraje(this.scanner);
        this.controladorMision = new ControladorMision(this.scanner);
        this.persistenciaPartida = new PersistenciaPartida();
    }

    /**
     * Inicia la aplicación, gestiona la carga de partidas y el bucle de reinicio.
     */
    public void iniciar() {
        System.out.println("===== GTA: Graph Theft Auto =====");
        boolean continuarJugando = true;
        while (continuarJugando) {
            String nombre = "";
            boolean cancelar = false;
            while (nombre.isEmpty() && !cancelar) {
                System.out.print("Ingrese su nombre de usuario (C para cancelar): ");
                nombre = scanner.nextLine().trim().toLowerCase();
                if (nombre.equals("c")) cancelar = true;
                else if (nombre.isEmpty()) System.out.println("❌ El nombre de usuario no puede estar vacío.");
            }

            if (cancelar) continuarJugando = false;
            else {
                File archivoPartida = new File(nombre + ".csv");
                this.jugador = new Jugador(nombre);
                if (archivoPartida.exists()) {
                    System.out.print("¿Desea cargar la partida guardada? (S/N): ");
                    String respuesta = validarRespuestaSN();
                    if (respuesta.equals("S")) persistenciaPartida.cargarPartida(this.jugador, nombre + ".csv");
                }

                buclePrincipal();

                System.out.print("¿Desea iniciar otra partida? (S/N): ");
                String respuesta = validarRespuestaSN();
                continuarJugando = respuesta.equals("S");
            }
        }

        System.out.println("¡Partida terminada!");
    }

    /**
     * Bucle principal que mantiene el juego vivo mientras el jugador tenga dinero y no decida salir.
     */
    private void buclePrincipal() {
        boolean jugando = true;
        while (jugando && jugador.obtenerDinero() > 0) {
            boolean salir = bucleDia();

            if (salir) {
                System.out.println("Guardando partida...");
                persistenciaPartida.guardarPartida(jugador);
                System.out.println("¡Partida guardada!");
                jugando = false;
            } else if (jugador.obtenerDinero() <= 0) {
                System.out.println("\n💀 GAME OVER: No tenés más dinero para jugar.");
                persistenciaPartida.eliminarPartidaGuardada(jugador);
                jugando = false;
            }
        }
    }

    /**
     * Gestiona las acciones disponibles durante un día.
     * @return true si el jugador decide salir del juego, false si el día termina.
     */
    private boolean bucleDia() {
        mostrarEstadoDia();
        boolean diaTerminado = false;
        boolean salirJuego = false;
        while (!diaTerminado && jugador.obtenerDinero() > 0 && !salirJuego) {
            mostrarMenuJuegoPrincipal();

            int opcion = leerOpcion();
            switch (opcion) {
                case 1:
                    boolean misionIniciada = controladorMision.procesarDiaDeMision(jugador);
                    if (misionIniciada) {
                        System.out.println("\n⏰ FIN DEL DÍA " + jugador.obtenerDiaActual());
                        cobrarMantenimiento();
                        jugador.avanzarDia();
                        diaTerminado = true;
                    }
                    break;
                case 2:
                    menuGaraje.ejecutar(jugador);
                    break;
                case 3:
                    menuConcesionario.ejecutar(jugador);
                    break;
                case 4:
                    salirJuego = true;
                    break;
                default:
                    break;
            }
        }
        return salirJuego;
    }

    private void mostrarMenuJuegoPrincipal() {
        System.out.println("\n--------------------------------");
        System.out.println("1. Iniciar Nueva Misión");
        System.out.println("2. Gestionar Garaje");
        System.out.println("3. Concesionario");
        System.out.println("4. Salir");
        System.out.print("Elija una opción: ");
    }

    private void mostrarEstadoDia() {
        System.out.println("\n================================");
        System.out.println("DÍA " + jugador.obtenerDiaActual());
        System.out.println("================================");
        System.out.println("CONDUCTOR: " + jugador.obtenerNombre());
        System.out.println("DINERO: $" + jugador.obtenerDinero());
        System.out.println("CRÉDITOS GARAJE: " + jugador.obtenerCreditosGaraje());
        System.out.println("VEHÍCULOS: " + jugador.cantidadVehiculos());
        System.out.println("================================");
    }

    /**
     * Cobra el mantenimiento diario de los vehículos.
     * Maneja la excepción si el jugador no puede pagar, forzando el Game Over.
     */
    private void cobrarMantenimiento() {
        double costoTotal = jugador.calcularMantenimientoDiario();
        System.out.println("💳 Costo de mantenimiento del día: -$" + costoTotal);
        
        try {
            jugador.descontarDinero(costoTotal);
            System.out.println("✅ Pago realizado. Dinero restante: $" + jugador.obtenerDinero());
        } catch (ExcepcionJugador e) {
            System.out.println("❌ " + e.getMessage());
            System.out.println("💸 No tenés dinero suficiente para pagar el mantenimiento.");
            jugador.establecerDinero(0);
        }
    }

    private int leerOpcion() {
        String entrada = scanner.nextLine().trim();
        int resultado = -1;
        try {
            int opcion = Integer.parseInt(entrada);
            if (opcion < 1 || opcion > 4) System.out.println("❌ Opción inválida. Ingrese un número del 1 al 4.");
            else resultado = opcion;
        } catch (NumberFormatException e) {
            System.out.println("❌ Opción inválida. Ingrese un número.");
        }
        return resultado;
    }

    private String validarRespuestaSN() {
        String respuesta = "";
        boolean esValida = false;
        while (!esValida) {
            respuesta = scanner.nextLine().trim().toUpperCase();
            if (respuesta.equals("S") || respuesta.equals("N"))
                esValida = true;
            else
                System.out.print("❌ Entrada inválida. Ingrese S o N: ");
        }
        return respuesta;
    }
}