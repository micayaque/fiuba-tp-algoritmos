package org.ayed.gta.modelado;

import org.ayed.tda.lista.Lista;
import org.ayed.gta.util.TipoVehiculo;
import org.ayed.tda.iterador.Iterador;

public class Concesionario {
    private Lista<Vehiculo> vehiculos;

    public Concesionario() {
        this.cargarVehiculos();
    }

    public void cargarVehiculos() {
        this.vehiculos = new CatalogoVehiculos().crearVehiculos();
    }

    /**
     * Busca vehículos por nombre (búsqueda parcial "comienza con").
     *
     * @param textoBuscado El texto que el jugador ingresó.
     * @return Una nueva Lista con los vehículos que coinciden.
     */
    public Lista<Vehiculo> buscarPorNombre(String textoBuscado) {
        Lista<Vehiculo> resultados = new Lista<>();
        Iterador<Vehiculo> iterador = this.vehiculos.iterador();
        String textoNormalizado = textoBuscado == null ? "" : textoBuscado.toLowerCase().trim();
        while (iterador.haySiguiente()) {
            Vehiculo vehiculoActual = iterador.dato();
            String nombreVehiculo = vehiculoActual.obtenerNombre();
            if ((vehiculoActual.obtenerTipo() == TipoVehiculo.AUTO || vehiculoActual.obtenerTipo() == TipoVehiculo.MOTO) &&
                nombreVehiculo.toLowerCase().startsWith(textoNormalizado)) {
                resultados.agregar(vehiculoActual);
            }
            iterador.siguiente();
        }
        return resultados;
    }

    public Lista<Vehiculo> buscarPorMarca(String marcaBuscada) {
        Lista<Vehiculo> resultados = new Lista<>();
        Iterador<Vehiculo> iterador = this.vehiculos.iterador();
        String marcaNormalizada = marcaBuscada == null ? "" : marcaBuscada.toLowerCase().trim();
        while (iterador.haySiguiente()) {
            Vehiculo vehiculoActual = iterador.dato();
            String marcaVehiculo = vehiculoActual.obtenerMarca();
            if ((vehiculoActual.obtenerTipo() == TipoVehiculo.AUTO || vehiculoActual.obtenerTipo() == TipoVehiculo.MOTO) &&
                marcaVehiculo.toLowerCase().startsWith(marcaNormalizada)) {
                resultados.agregar(vehiculoActual);
            }
            iterador.siguiente();
        }
        return resultados;
    }

    public Vehiculo comprarVehiculo(String nombreExacto) {
        Iterador<Vehiculo> iterador = this.vehiculos.iterador();
        Vehiculo comprado = null;
        boolean encontrado = false;
        while (iterador.haySiguiente() && !encontrado) {
            Vehiculo vehiculoActual = iterador.dato();
            String nombreVehiculo = vehiculoActual.obtenerNombre();
            if ((vehiculoActual.obtenerTipo() == TipoVehiculo.AUTO || vehiculoActual.obtenerTipo() == TipoVehiculo.MOTO) &&
                nombreVehiculo.equals(nombreExacto)) {
                iterador.eliminar();
                comprado = vehiculoActual;
                encontrado = true;
            } else {
                iterador.siguiente();
            }
        }
        return comprado;
    }

    /**
     * Devuelve un vehículo al inventario del concesionario.
     * @param vehiculo El vehículo a devolver.
     */
    public void devolverVehiculo(Vehiculo vehiculo) {
        this.vehiculos.agregar(vehiculo);
    }
}