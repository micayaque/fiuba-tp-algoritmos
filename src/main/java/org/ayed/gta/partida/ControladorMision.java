package org.ayed.gta.partida;

import org.ayed.gta.modelado.Exotico;
import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.gta.util.Coordenada;
import org.ayed.gta.util.Dificultad;
import org.ayed.gta.util.ExcepcionGaraje;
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
                if (vehiculo.obtenerGasolinaActual() <= 0) {
                    System.out.println("❌ El vehículo no tiene gasolina. Debes cargar combustible para iniciar una misión.");
                    resultado = true; // Se intentó pero falló por gasolina (cuenta como turno usado si se quiere)
                } else {
                    prepararMapa(dificultad);
                    boolean victoria = jugarMision(dificultad, vehiculo, jugador);

                    if (victoria) procesarVictoria(jugador, dificultad);
                    else procesarDerrota();

                    resultado = true;
                }
            }
        }
        return resultado;
    }

    private Dificultad seleccionarDificultad() {
        Dificultad dificultad = null;
        boolean cancelar = false;
        while (dificultad == null && !cancelar) {
            System.out.println("\nSELECCIONE LA DIFICULTAD:");
            System.out.println("1. FÁCIL (1000s, $1000, 10 créditos)");
            System.out.println("2. MODERADA (500s, $2500, 20 créditos)");
            System.out.println("3. DIFÍCIL (250s, $7500, 50 créditos, Vehículo restringido)");
            System.out.print("Ingrese opción (0 para cancelar la misión): ");
            int opcion = leerOpcionDificultad();
            if (opcion == 0) cancelar = true;
            else if (opcion == 2) dificultad = Dificultad.MODERADA;
            else if (opcion == 3) dificultad = Dificultad.DIFICIL;
            else if (opcion == 1) dificultad = Dificultad.FACIL;
        }
        if (cancelar) System.out.println("⚠ Misión cancelada.");
        return dificultad;
    }

    private Vehiculo seleccionarVehiculoParaMision(Jugador jugador, Dificultad dificultad) {
        Vector<Vehiculo> vehiculosGaraje = jugador.obtenerListaVehiculos();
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
                
                if (opcion == 0) {
                    System.out.println("⚠ Misión cancelada.");
                    seleccionValida = true;
                    elegido = null;
                } else {
                    int index = opcion - 1;
                    if (index >= 0 && index < aptos.tamanio()) {
                        elegido = aptos.dato(index);
                        System.out.println("Gasolina disponible: " + elegido.obtenerGasolinaActual() + " L");
                        seleccionValida = true;
                    } else System.out.println("Selección inválida.");
                }
            }
        }
        return elegido;
    }

    private void prepararMapa(Dificultad dif) {
        this.mapaActual = new Mapa("mapas/ciudad.txt"); // Asegúrate de que este archivo exista para los tests o usa un mock
        this.mapaActual.generarMapaValido();
        this.mapaActual.agregarItemsAleatorios(dif.obtenerCantidadCongestiones(), TipoCasillero.CONGESTION);
        this.mapaActual.agregarItemsAleatorios(dif.obtenerCantidadRecompensas(), TipoCasillero.RECOMPENSA);
        this.gps = new GPS(this.mapaActual);
    }

    private boolean jugarMision(Dificultad dificultad, Vehiculo vehiculo, Jugador jugador) {
        limpiarRecompensasExtra();
        double tiempoRestante = dificultad.obtenerTiempoLimite();
        Coordenada posActual = new Coordenada(this.mapaActual.obtenerFilaInicio(), this.mapaActual.obtenerColInicio());
        Coordenada destino = new Coordenada(this.mapaActual.obtenerFilaDestino(), this.mapaActual.obtenerColDestino());

        boolean enMision = true;
        boolean exito = false;

        System.out.println("\n🏁 CONDUCÍ HACIA EL DESTINO 🏁");

        while (enMision) {
            Lista<String> ruta = this.gps.obtenerCamino(posActual);
            this.mapaActual.imprimirMapa(posActual, ruta);

            System.out.printf("🏎️ %s | ⛽ %.1f L | 🛣️ %.1f km | ⏳ %.1f s\n",
                    vehiculo.obtenerMarca(), vehiculo.obtenerGasolinaActual(), vehiculo.obtenerKilometraje(), tiempoRestante);

            System.out.print("Movimiento (WASD)/C para cancelar la misión: ");
            String input = "";
            if (scanner.hasNextLine()) {
                input = scanner.nextLine().trim().toUpperCase();
            } else {
                enMision = false; // Se acabó el input (en tests)
                continue;
            }

            int dF = 0, dC = 0;
            boolean movimientoValido = true;
            switch (input) {
                case "C":
                    System.out.println("⚠ Misión cancelada.");
                    enMision = false;
                    break;
                case "W": dF = -1; break;
                case "S": dF = 1; break;
                case "A": dC = -1; break;
                case "D": dC = 1; break;
                default:
                    System.out.println("Tecla inválida");
                    movimientoValido = false;
                    break;
            }

            if (movimientoValido && enMision) {
                int nF = posActual.obtenerFila() + dF;
                int nC = posActual.obtenerColumna() + dC;
                TipoCasillero terreno = mapaActual.obtenerCasillero(nF, nC);

                if (terreno == TipoCasillero.EDIFICIO) {
                    System.out.println("💥 ¡Chocaste contra un edificio!");
                    tiempoRestante -= 5.0;
                } else {
                    posActual = new Coordenada(nF, nC);
                    vehiculo.avanzar();

                    double factorCongestion = (terreno == TipoCasillero.CONGESTION) ? 5.0 : 1.0;
                    double velocidad = vehiculo.obtenerVelocidadMaxima();
                    // Fórmula simple de tiempo: distancia (100m ficticios) / velocidad
                    double tiempoGastado = (factorCongestion / velocidad) * 100.0;
                    tiempoRestante -= tiempoGastado;

                    if (terreno == TipoCasillero.RECOMPENSA) {
                        registrarRecompensaExtra();
                        mapaActual.establecerCasillero(nF, nC, TipoCasillero.CALLE);
                    }

                    if (posActual.equals(destino)) {
                        enMision = false;
                        exito = true;
                    } 
                }
                
                // Chequeo de derrota post-movimiento
                if (enMision) { // Solo si no ganó ni canceló
                    if (vehiculo.obtenerGasolinaActual() <= 0) {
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

    private void registrarRecompensaExtra() {
        this.creditosRecompensaPendiente += CREDITOS_POR_RECOMPENSA;
        System.out.println("✨ Recompensa recogida (" + CREDITOS_POR_RECOMPENSA + " créditos). Se entregará si completas la misión.");
        if (!this.exoticoPendiente && Math.random() < PROBABILIDAD_EXOTICO) this.exoticoPendiente = true;
    }

    private void aplicarRecompensasExtra(Jugador jugador) {
        if (this.creditosRecompensaPendiente > 0) {
            // CORREGIDO: Usar métodos reales de Jugador/Garaje
            jugador.obtenerGaraje().agregarCreditos(this.creditosRecompensaPendiente);
            System.out.println("Créditos extra obtenidos: " + this.creditosRecompensaPendiente);
        }
        if (this.exoticoPendiente) {
            System.out.println("🎁 ¡INCREÍBLE! Encontraste un vehículo EXÓTICO.");
            // CORREGIDO: Constructor Exotico(nombre, precio, capacidad, km, velMax, ruedas, marca)
            Exotico premio = new Exotico("V12 Beast", 50000, 60, 0, 300, 4, "Lamborghini");
            try {
                jugador.agregarVehiculo(premio);
            } catch (ExcepcionGaraje e) {
                System.out.println("⚠ " + e.getMessage());
            }
        }
        limpiarRecompensasExtra();
    }

    private void procesarVictoria(Jugador jugador, Dificultad dificultad) {
        System.out.println("\n🎉 ¡MISIÓN EXITOSA!");
        double plata = dificultad.obtenerRecompensaDinero();
        int creditos = dificultad.obtenerRecompensaCreditos();
        
        // CORREGIDO: Llamadas individuales
        jugador.agregarDinero(plata);
        jugador.obtenerGaraje().agregarCreditos(creditos);
        
        System.out.println("Ganaste $" + plata + " y " + creditos + " créditos.");
        aplicarRecompensasExtra(jugador);
    }

    private void procesarDerrota() {
        System.out.println("\n❌ MISIÓN FALLIDA.");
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

    private int leerOpcionDificultad() {
        if (!scanner.hasNextLine()) return 0; // Para evitar bloqueo en tests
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
        if (!scanner.hasNextLine()) return 0;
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