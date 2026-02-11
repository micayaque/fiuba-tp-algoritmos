package org.ayed.gta.interfaz;

import org.ayed.gta.modelado.Concesionario;
import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.gta.util.ExcepcionConcesionario;
import org.ayed.gta.util.ExcepcionGaraje;
import org.ayed.gta.util.ExcepcionJugador;
import org.ayed.gta.util.TipoVehiculo;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;

import java.util.Scanner;

public class MenuConcesionario {
    private final Scanner scanner;
    private final Concesionario concesionario;

    /**
     * Crea el menú del concesionario con el scanner y el concesionario que va a gestionar.
     *
     * @param scanner Scanner de entrada para interactuar con el usuario
     * @param concesionario Concesionario que va a gestionar
     */
    public MenuConcesionario(Scanner scanner, Concesionario concesionario) {
        this.scanner = scanner;
        this.concesionario = concesionario;
    }

    /**
     * Ejecuta el bucle del menú del concesionario para el jugador dado.
     *
     * @param jugador Jugador actual
     */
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

    /**
     * Imprime en consola la lista de vehículos agrupada por tipo.
     *
     * @param vehiculos Vehículos a mostrar
     */
    private void mostrarConcesionario(Lista<Vehiculo> vehiculos) {
        if (!vehiculos.vacio()) {
            System.out.println("\n----- VEHÍCULOS DISPONIBLES EN EL CONCESIONARIO -----");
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

    /**
     * Solicita un texto de búsqueda por nombre y muestra los resultados.
     */
    private void buscarPorNombre() {
        System.out.print("Ingrese el nombre del vehículo a buscar: ");
        String nombre = scanner.nextLine();
        Lista<Vehiculo> resultados = concesionario.buscarPorNombre(nombre);
        mostrarConcesionario(resultados);
    }

    /**
     * Solicita un texto de búsqueda por marca y muestra los resultados.
     */
    private void buscarPorMarca() {
        System.out.print("Ingrese la marca del vehículo a buscar: ");
        String marca = scanner.nextLine();
        Lista<Vehiculo> resultados = concesionario.buscarPorMarca(marca);
        mostrarConcesionario(resultados);
    }

    /**
     * Gestiona el flujo de compra de vehículos para el jugador dado.
     *
     * @param jugador jugador actual
     */
    private void comprarVehiculo(Jugador jugador) {
        Lista<Vehiculo> vehiculos = concesionario.buscarPorNombre("");
        if (!vehiculos.vacio()) {
            mostrarConcesionario(vehiculos);

            System.out.println("\nIngrese el nombre exacto del vehículo a comprar (ENTER para cancelar): ");
            String nombreExacto = scanner.nextLine().trim();            
            if (!nombreExacto.isEmpty()) {
                try {
                    this.concesionario.venderVehiculoAJugador(jugador, nombreExacto);
                    System.out.println("✅ ¡Compra exitosa! Disfrutá tu nuevo vehículo.");
                    System.out.println("Dinero restante: $" + jugador.obtenerDinero());
                } catch (ExcepcionGaraje e) {
                    System.out.println("⚠ " + e.getMessage());
                    System.out.println("✅ La compra se realizó correctamente.");
                    System.out.println("Dinero restante: $" + jugador.obtenerDinero());
                } catch (ExcepcionConcesionario | ExcepcionJugador e) {
                    System.out.println("❌ " + e.getMessage());
                }
            } else System.out.println("❌ Selección cancelada.");
        } else System.out.println("❌ No se encontraron vehículos disponibles en el concesionario."); 
    }

    /**
     * Lee una opción del menú en el rango 1-4.
     *
     * @return opción seleccionada, o -1 si es inválida
     */
    private int leerOpcion() {
        String entrada = scanner.nextLine().trim();
        int resultado = -1;
        try {
            int opcion = Integer.parseInt(entrada);
            if (opcion < 1 || opcion > 4) {
                System.out.println("❌ Opción inválida. Ingrese un número del 1 al 4.");
            } else {
                resultado = opcion;
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Opción inválida. Ingrese un número.");
        }
        return resultado;
    }
}