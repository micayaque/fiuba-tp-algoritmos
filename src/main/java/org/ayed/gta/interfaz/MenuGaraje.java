package org.ayed.gta.interfaz;

import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.gta.util.ExcepcionGaraje;
import org.ayed.tda.vector.Vector;

import java.util.Scanner;

public class MenuGaraje {
    private final Scanner scanner;

    /**
     * Crea el menu de gestion de garaje con el scanner de entrada.
     *
     * @param scanner Scanner para leer entradas del usuario
     */
    public MenuGaraje(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Ejecuta el bucle principal del menu de garaje para el jugador dado.
     *
     * @param jugador Jugador actual
     */
    public void ejecutar(Jugador jugador) {
        boolean enMenu = true;
        while (enMenu) {
             mostrarMenu(jugador);

            int opcion = leerNumeroRango(1, 5);

            switch (opcion) {
                case 1:
                    jugador.obtenerGaraje().mostrarVehiculos();
                    break;
                case 2:
                    ampliarGaraje(jugador);
                    break;
                case 3:
                    venderVehiculo(jugador);
                    break;
                case 4:
                    cargarGasolina(jugador);
                    break;
                case 5:
                    enMenu = false;
                    break;
                default:
                    System.out.println("Opción inválida.");
            }
        }
    }

    /**
     * Muestra el menu con el estado actual del garaje.
     *
     * @param jugador Jugador actual
     */
    private void mostrarMenu(Jugador jugador) {
        System.out.println("\n===== GESTIÓN DE GARAJE =====");
        System.out.println("Capacidad: " + jugador.obtenerGaraje().obtenerTamanio() + "/" + jugador.obtenerGaraje().getCapacidad());
        System.out.println("Créditos disponibles: " + jugador.obtenerCreditosGaraje());
        System.out.println("Valor total: $" + jugador.obtenerGaraje().obtenerValorTotal());
        System.out.println("Mantenimiento diario: $" + jugador.obtenerGaraje().obtenerCostoMantenimiento());
        System.out.println("-------------------------------------");
        System.out.println("1. Ver vehículos");
        System.out.println("2. Ampliar garaje (50 créditos)");
        System.out.println("3. Vender vehículo");
        System.out.println("4. Cargar combustible");
        System.out.println("5. Volver");
        System.out.print("Elija opción: ");
    }

    /**
     * Intenta ampliar el garaje, manejando posibles errores de credito/capacidad.
     *
     * @param jugador Jugador actual
     */
    private void ampliarGaraje(Jugador jugador) {
        try {
            jugador.obtenerGaraje().mejorarGaraje();
            System.out.println("✅ Garaje ampliado. Nueva capacidad: " + jugador.obtenerGaraje().getCapacidad());
        } catch (ExcepcionGaraje e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    /**
     * Muestra los vehiculos y permite vender uno seleccionado.
     *
     * @param jugador Jugador actual
     */
    private void venderVehiculo(Jugador jugador) {
        Vector<Vehiculo> vehiculos = jugador.obtenerGaraje().obtenerVehiculos();
        if (vehiculos.tamanio() == 0) System.out.println("❌ No tenés vehículos para vender.");
        else {
            jugador.obtenerGaraje().listaParaVenta();
            System.out.print("Seleccione vehículo a vender (0 para cancelar): ");

            int index = leerNumeroRango(0, vehiculos.tamanio());
            boolean salirVenta = false;

            if (index == 0) {
                System.out.println("ℹ️ Venta cancelada.");
                salirVenta = true;
            }

            if (!salirVenta && index > 0 && index <= vehiculos.tamanio()) {
                try {
                    jugador.obtenerGaraje().venderVehiculo(index - 1, jugador);
                    System.out.println("✅ Vehículo vendido con éxito.");
                } catch (ExcepcionGaraje e) {
                    System.out.println("❌ " + e.getMessage());
                }
            }
        }
    }
    

    /**
     * Lee un numero dentro del rango indicado desde la entrada.
     *
     * @param min Minimo permitido (inclusive)
     * @param max Maximo permitido (inclusive)
     * @return Numero valido, o -1 si la entrada es invalida
     */
    private int leerNumeroRango(int min, int max) {
        String entrada = scanner.nextLine().trim();
        int resultado = -1;
        try {
            int numero = Integer.parseInt(entrada);
            if (numero < min || numero > max) {
                System.out.println("❌ Número inválido. Ingrese un número entre " + min + " y " + max + ".");
            } else {
                resultado = numero;
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Entrada inválida. Ingrese un número.");
        }
        return resultado;
    }

    /**
     * Gestiona la carga de combustible de uno o todos los vehiculos.
     *
     * @param jugador Jugador actual
     */
    private void cargarGasolina(Jugador jugador) {
        Vector<Vehiculo> vehiculosJugador = jugador.obtenerGaraje().obtenerVehiculos();

        if (vehiculosJugador.vacio()) System.out.println("❌ No tenés vehículos en el garaje.");
        else {
            boolean enMenu = true;
            while (enMenu) {
                System.out.println("\n=== CARGAR COMBUSTIBLE ===");
                System.out.println("Dinero disponible: $" + jugador.obtenerDinero());
                System.out.println("-------------------------------------");

                for (int i = 0; i < vehiculosJugador.tamanio(); i++) {
                    Vehiculo v = vehiculosJugador.dato(i);
                    double faltaCargar = v.obtenerCapacidadGasolina() - v.obtenerGasolinaActual();
                    System.out.println((i + 1) + ". " + v.obtenerNombre() + " | Gasolina: " + v.obtenerGasolinaActual() + "/" + v.obtenerCapacidadGasolina() + "L (Falta: " + faltaCargar + "L)");
                }

                System.out.println((vehiculosJugador.tamanio() + 1) + ". Cargar TODOS los vehículos");
                System.out.println((vehiculosJugador.tamanio() + 2) + ". Volver");
                System.out.print("Elija opción: ");

                int opcion = leerNumeroRango(1, vehiculosJugador.tamanio() + 2);
                
                if(opcion != -1) {
                    if (opcion == vehiculosJugador.tamanio() + 2) enMenu = false;
                    else if (opcion == vehiculosJugador.tamanio() + 1) {
                        try {
                            jugador.obtenerGaraje().cargaMasiva(jugador);
                            System.out.println("✅ Todos los vehículos han sido cargados con combustible.");
                            System.out.println("Dinero restante: $" + jugador.obtenerDinero());
                        } catch (ExcepcionGaraje e) {
                            System.out.println("❌ " + e.getMessage());
                        }
                    } else cargarVehiculoIndividual(jugador, opcion - 1);
                }
            }
        }
    }

    /**
     * Gestiona la carga de combustible para un vehiculo especifico.
     *
     * @param jugador Jugador actual
     * @param vehiculo Vehiculo a cargar
     * @param faltaCargar Litros faltantes para llenar el tanque
     */
    private void cargarVehiculoIndividual(Jugador jugador, int indiceVehiculo) {
        System.out.println("Seleccione opción de carga:");
        System.out.println("1. Cargar cantidad específica\n2. Llenar tanque");
        System.out.print("Elija opción: ");
        int opcion = leerNumeroRango(1, 2);
        try {
            if (opcion == 1) {
                System.out.print("Ingrese litros a cargar: ");
                int litros = leerNumero();
                jugador.obtenerGaraje().cargarGasolina(indiceVehiculo, litros, jugador);
            } else jugador.obtenerGaraje().cargarTanqueCompleto(indiceVehiculo, jugador);
            System.out.println("✅ Carga completada con éxito.");
        } catch (ExcepcionGaraje e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    /**
     * Lee un numero entero desde la entrada.
     *
     * @return Numero ingresado, o -1 si la entrada es invalida
     */
    private int leerNumero() {
        String entrada = scanner.nextLine().trim();
        int resultado = -1;
        try {
            resultado = Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            System.out.println("❌ Entrada inválida. Ingrese un número.");
        }
        return resultado;
    }

}
