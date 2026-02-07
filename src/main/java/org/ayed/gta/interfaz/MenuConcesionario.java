package org.ayed.gta.interfaz;

import org.ayed.gta.modelado.Concesionario;
import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.gta.util.ExcepcionGaraje;
import org.ayed.gta.util.TipoVehiculo;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;

import java.util.Scanner;

public class MenuConcesionario {
    private final Scanner scanner;
    private final Concesionario concesionario;

    public MenuConcesionario(Scanner scanner, Concesionario concesionario) {
        this.scanner = scanner;
        this.concesionario = concesionario;
    }

    public void ejecutar(Jugador jugador) {
        boolean enMenu = true;
        while (enMenu) {
            System.out.println("\n===== CONCESIONARIO =====");
            System.out.println("Dinero disponible: $" + jugador.obtenerDinero());
            System.out.println("--------------------------------");
            System.out.println("1. Buscar por nombre");
            System.out.println("2. Buscar por marca");
            System.out.println("3. Comprar vehículo");
            System.out.println("4. Volver");
            System.out.print("Elija opción: ");

            int opcion = leerOpcion();

            switch (opcion) {
                case 1:
                    buscarPorNombre();
                    break;
                case 2:
                    buscarPorMarca();
                    break;
                case 3:
                    comprarVehiculo(jugador);
                    break;
                case 4:
                    enMenu = false;
                    break;
                default:
                    break;
            }
        }
    }

    private void mostrarConcesionario(Lista<Vehiculo> vehiculos) {
        if (!vehiculos.vacio()) {
            System.out.println("\n----- VEHÍCULOS DISPONIBLES -----");
            System.out.println("\nAutos:");
            Iterador<Vehiculo> itAutos = vehiculos.iterador();
            while (itAutos.haySiguiente()) {
                Vehiculo v = itAutos.dato();
                if (v.obtenerTipo() == TipoVehiculo.AUTO) {
                    System.out.println("- " + v.obtenerNombre() + " - " + v.obtenerMarca() + " (" + v.obtenerTipo() + ") - $" + v.obtenerPrecio());
                    System.out.println("  Vel. Máx: " + v.obtenerVelocidadMaxima() + " km/h | Capacidad: " + v.obtenerCapacidadGasolina() + "L");
                }
                itAutos.siguiente();
            }

            System.out.println("\nMotos:");
            Iterador<Vehiculo> itMotos = vehiculos.iterador();
            while (itMotos.haySiguiente()) {
                Vehiculo v = itMotos.dato();
                if (v.obtenerTipo() == TipoVehiculo.MOTO) {
                    System.out.println("- " + v.obtenerNombre() + " - " + v.obtenerMarca() + " (" + v.obtenerTipo() + ") - $" + v.obtenerPrecio());
                    System.out.println("  Vel. Máx: " + v.obtenerVelocidadMaxima() + " km/h | Capacidad: " + v.obtenerCapacidadGasolina() + "L");
                }
                itMotos.siguiente();
            }
        } else {
            System.out.println("No se encontraron vehículos.");
        }
    }

    private void buscarPorNombre() {
        System.out.print("Ingrese el nombre del vehículo a buscar: ");
        String nombre = scanner.nextLine();
        Lista<Vehiculo> resultados = concesionario.buscarPorNombre(nombre);
        mostrarConcesionario(resultados);
    }

    private void buscarPorMarca() {
        System.out.print("Ingrese la marca del vehículo a buscar: ");
        String marca = scanner.nextLine();
        Lista<Vehiculo> resultados = concesionario.buscarPorMarca(marca);
        mostrarConcesionario(resultados);
    }

    private void comprarVehiculo(Jugador jugador) {
        Lista<Vehiculo> vehiculos = concesionario.buscarPorNombre("");
        if (!vehiculos.vacio()) {
            System.out.println("\n----- VEHÍCULOS DISPONIBLES PARA COMPRAR -----");
            System.out.println("\nAutos:");
            Iterador<Vehiculo> itAutos = vehiculos.iterador();
            while (itAutos.haySiguiente()) {
                Vehiculo v = itAutos.dato();
                if (v.obtenerTipo() == TipoVehiculo.AUTO) System.out.println("- " + v.obtenerNombre() + " - $" + v.obtenerPrecio());
                itAutos.siguiente();
            }

            System.out.println("\nMotos:");
            Iterador<Vehiculo> itMotos = vehiculos.iterador();
            while (itMotos.haySiguiente()) {
                Vehiculo v = itMotos.dato();
                if (v.obtenerTipo() == TipoVehiculo.MOTO) System.out.println("- " + v.obtenerNombre() + " - $" + v.obtenerPrecio());
                itMotos.siguiente();
            }

            System.out.println("\nIngrese el nombre exacto del vehículo a comprar (ENTER para cancelar): ");
            String nombreExacto = scanner.nextLine().trim();            
            if (!nombreExacto.isEmpty()) {
                Vehiculo vehiculoSeleccionado = null;
                Iterador<Vehiculo> it = vehiculos.iterador();
                while (it.haySiguiente()) {
                    Vehiculo v = it.dato();
                    if (v.obtenerNombre().equals(nombreExacto)) vehiculoSeleccionado = v;
                    it.siguiente();
                }

                if (vehiculoSeleccionado == null) {
                    System.out.println("❌ Vehículo no encontrado. Debe ingresar el nombre exacto.");
                } else if (jugador.obtenerDinero() < vehiculoSeleccionado.obtenerPrecio()) {
                    System.out.println("❌ No tienes suficiente dinero. Necesitas $" + vehiculoSeleccionado.obtenerPrecio());
                } else {
                    Vehiculo vehiculo = concesionario.comprarVehiculo(nombreExacto);
                    if (vehiculo != null) {
                        jugador.descontarDinero(vehiculo.obtenerPrecio());
                        try {
                            jugador.agregarVehiculo(vehiculo);
                            System.out.println("✅ ¡" + vehiculo.obtenerNombre() + " Comprado exitosamente!");
                        } catch (ExcepcionGaraje e) {
                            System.out.println("⚠ " + e.getMessage());
                            System.out.println("✅ ¡" + vehiculo.obtenerNombre() + " Comprado exitosamente!");
                        }
                        System.out.println("Dinero restante: $" + jugador.obtenerDinero());
                    }
                }
            } else {
                System.out.println("❌ Selección cancelada.");
            }
        } else {
            System.out.println("❌ No se encontraron vehículos disponibles en el concesionario.");
        }
    }

    private int leerOpcion() {
        String entrada = scanner.nextLine().trim();
        try {
            int opcion = Integer.parseInt(entrada);
            if (opcion < 1 || opcion > 4) {
                System.out.println("❌ Opción inválida. Ingrese un número del 1 al 4.");
                return -1;
            }
            return opcion;
        } catch (NumberFormatException e) {
            System.out.println("❌ Opción inválida. Ingrese un número.");
            return -1;
        }
    }
}
