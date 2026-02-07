package org.ayed.gta.interfaz;

import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.gta.util.ExcepcionGaraje;
import org.ayed.tda.vector.Vector;

import java.util.Scanner;

public class MenuGaraje {
    private final Scanner scanner;

    public MenuGaraje(Scanner scanner) {
        this.scanner = scanner;
    }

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

    private void ampliarGaraje(Jugador jugador) {
        try {
            jugador.obtenerGaraje().mejorarGaraje();
            System.out.println("✅ Garaje ampliado. Nueva capacidad: " + jugador.obtenerGaraje().getCapacidad());
        } catch (ExcepcionGaraje e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private void venderVehiculo(Jugador jugador) {
        Vector<Vehiculo> vehiculos = jugador.obtenerGaraje().obtenerVehiculos();
        if (vehiculos.tamanio() == 0) {
            System.out.println("❌ No tenés vehículos para vender.");
        } else {
            System.out.println("\nVehículos en el garaje:");
            for (int i = 0; i < vehiculos.tamanio(); i++) {
                Vehiculo v = vehiculos.dato(i);
                System.out.println((i + 1) + ". " + v.obtenerNombre() + " - $" + v.obtenerPrecio() + " (Venta: $" + (v.obtenerPrecio() * 0.6) + ")");
            }

            System.out.print("Seleccione vehículo a vender (0 para cancelar): ");
            int index = leerNumeroRango(0, vehiculos.tamanio());
            boolean salirVenta = false;

            if (index == 0) {
                System.out.println("ℹ️ Venta cancelada.");
                salirVenta = true;
            }

            if (!salirVenta && index > 0 && index <= vehiculos.tamanio()) {
                Vehiculo vendido = vehiculos.dato(index - 1);
                double precioVenta = vendido.obtenerPrecio() * 0.6;
                jugador.eliminarVehiculo(vendido.obtenerNombre());
                jugador.agregarDinero(precioVenta);
                System.out.println("✅ " + vendido.obtenerNombre() + " vendido por $" + precioVenta);
            }
        }
    }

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

    private void cargarGasolina(Jugador jugador) {
        Vector<Vehiculo> vehiculos = jugador.obtenerGaraje().obtenerVehiculos();

        if (vehiculos.vacio()) {
            System.out.println("❌ No tenés vehículos en el garaje.");
        } else {
            boolean enMenu = true;
            while (enMenu) {
                System.out.println("\n=== CARGAR COMBUSTIBLE ===");
                System.out.println("Dinero disponible: $" + jugador.obtenerDinero());
                System.out.println("-------------------------------------");

                for (int i = 0; i < vehiculos.tamanio(); i++) {
                    Vehiculo v = vehiculos.dato(i);
                    double faltaCargar = v.obtenerCapacidadGasolina() - v.obtenerGasolinaActual();
                    System.out.println((i + 1) + ". " + v.obtenerNombre() + " | Gasolina: " + v.obtenerGasolinaActual() + "/" + v.obtenerCapacidadGasolina() + "L (Falta: " + faltaCargar + "L)");
                }

                System.out.println((vehiculos.tamanio() + 1) + ". Cargar TODOS los vehículos");
                System.out.println((vehiculos.tamanio() + 2) + ". Volver");
                System.out.print("Elija opción: ");

                int opcion = leerNumeroRango(1, vehiculos.tamanio() + 2);
                
                if(opcion != -1) {
                    if (opcion == vehiculos.tamanio() + 2) {
                        enMenu = false;
                    } else if (opcion == vehiculos.tamanio() + 1) {
                        double litrosTotales = 0;
                        for (int i = 0; i < vehiculos.tamanio(); i++) {
                            Vehiculo v = vehiculos.dato(i);
                            litrosTotales += (v.obtenerCapacidadGasolina() - v.obtenerGasolinaActual());
                        }

                        if (litrosTotales == 0) {
                            System.out.println("ℹ️ Todos los vehículos ya están con el tanque lleno.");
                        } else if (jugador.obtenerDinero() < litrosTotales) {
                            System.out.println("❌ No tenés suficiente dinero. Necesitas $" + litrosTotales);
                        } else {
                            for (int i = 0; i < vehiculos.tamanio(); i++) vehiculos.dato(i).cargarTanqueCompleto();
                            jugador.descontarDinero(litrosTotales);
                            System.out.println("✅ Todos los vehículos han sido cargados con combustible.");
                            System.out.println("Dinero restante: $" + jugador.obtenerDinero());
                        }
                    } else {
                        Vehiculo vehiculoSeleccionado = vehiculos.dato(opcion - 1);
                        double faltaCargar = vehiculoSeleccionado.obtenerCapacidadGasolina() - vehiculoSeleccionado.obtenerGasolinaActual();

                        if (faltaCargar == 0) {
                            System.out.println("ℹ️ El vehículo ya está con el tanque lleno.");
                        } else {
                            cargarVehiculoIndividual(jugador, vehiculoSeleccionado, faltaCargar);
                        }
                    }
                }
            }
        }
    }


    private void cargarVehiculoIndividual(Jugador jugador, Vehiculo vehiculo, double faltaCargar) {
        System.out.println("Seleccione opción de carga:");
        System.out.println("1. Cargar una cantidad específica");
        System.out.println("2. Cargar hasta el máximo");
        System.out.print("Elija opción: ");
        int opcionCarga = leerNumeroRango(1, 2);

        if (opcionCarga == 1) {
            System.out.print("Ingrese litros a cargar (max " + faltaCargar + "): ");
            int litros = leerNumero();
            if (litros <= 0 || litros > faltaCargar) {
                System.out.println("❌ Cantidad inválida.");
            } else if (jugador.obtenerDinero() < litros) {
                System.out.println("❌ No tenés suficiente dinero. Necesitas $" + litros);
            } else {
                vehiculo.cargarTanque(litros);
                jugador.descontarDinero(litros);
                System.out.println("✅ " + vehiculo.obtenerNombre() + " cargado con " + litros + "L");
                System.out.println("Dinero restante: $" + jugador.obtenerDinero());
            }
        } else if (opcionCarga == 2) {
            if (jugador.obtenerDinero() < faltaCargar) {
                System.out.println("❌ No tenés suficiente dinero. Necesitas $" + faltaCargar);
            } else {
                double litrosCargados = vehiculo.cargarTanqueCompleto();
                jugador.descontarDinero(litrosCargados);
                System.out.println("✅ " + vehiculo.obtenerNombre() + " cargado con " + litrosCargados + "L");
                System.out.println("Dinero restante: $" + jugador.obtenerDinero());
            }
        }
    }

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
