package org.ayed.gta.modelado;

import org.ayed.tda.lista.Lista;
import org.ayed.gta.util.ExcepcionConcesionario;
import org.ayed.gta.util.ExcepcionGaraje;
import org.ayed.gta.util.ExcepcionJugador;
import org.ayed.gta.util.TipoVehiculo;
import org.ayed.tda.iterador.Iterador;

public class Concesionario {
    private Lista<Vehiculo> vehiculos;

    /**
     * Constructor del Concesionario.
     * Inicializa el stock cargando los vehículos desde el catálogo.
     */
    public Concesionario() {
        cargarVehiculos();
    }

    /**
     * Resetea y carga la lista de vehículos disponibles desde el catálogo predeterminado.
     */
    private void cargarVehiculos() {
        this.vehiculos = new CatalogoVehiculos().crearVehiculos();
    }

    /**
    * Busca vehículos por nombre (búsqueda parcial).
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
                nombreVehiculo.toLowerCase().contains(textoNormalizado)) {
                resultados.agregar(vehiculoActual);
            }
            iterador.siguiente();
        }
        return resultados;
    }

    /**
     * Busca vehículos por marca (búsqueda parcial).
     *
     * @param marcaBuscada La marca que se desea buscar.
     * @return Una nueva Lista con los vehículos que coinciden con la marca.
     */
    public Lista<Vehiculo> buscarPorMarca(String marcaBuscada) {
        Lista<Vehiculo> resultados = new Lista<>();
        Iterador<Vehiculo> iterador = this.vehiculos.iterador();
        String marcaNormalizada = marcaBuscada == null ? "" : marcaBuscada.toLowerCase().trim();
        while (iterador.haySiguiente()) {
            Vehiculo vehiculoActual = iterador.dato();
            String marcaVehiculo = vehiculoActual.obtenerMarca();
            if ((vehiculoActual.obtenerTipo() == TipoVehiculo.AUTO || vehiculoActual.obtenerTipo() == TipoVehiculo.MOTO) &&
                marcaVehiculo.toLowerCase().contains(marcaNormalizada)) {
                resultados.agregar(vehiculoActual);
            }
            iterador.siguiente();
        }
        return resultados;
    }

    /**
     * Realiza la venta de un vehículo al jugador.
     * Verifica dinero disponible, descuenta dinero, entrega el vehículo y actualiza el stock.
     * Si el garaje está lleno, el vehículo se entrega a la zona de espera, pero se considera vendido.
     *
     * @param jugador El jugador que realiza la compra.
     * @param nombreExacto El nombre exacto del vehículo a comprar.
     * @throws ExcepcionConcesionario Si el vehículo no existe en el stock.
     * @throws ExcepcionJugador Si el jugador no tiene dinero suficiente.
     * @throws ExcepcionGaraje Se relanza si el vehículo va a la zona de espera (advertencia), aunque la venta se concreta.
     */
    public void venderVehiculoAJugador(Jugador jugador, String nombreExacto) {
        Iterador<Vehiculo> iterador = this.vehiculos.iterador();
        boolean encontrado = false;
        while (iterador.haySiguiente() && !encontrado) {
            Vehiculo vehiculoActual = iterador.dato();
            if (vehiculoActual.obtenerNombre().equalsIgnoreCase(nombreExacto)) {
                if (jugador.obtenerDinero() < vehiculoActual.obtenerPrecio()) throw new ExcepcionJugador("No tenés dinero suficiente. Cuesta $" + vehiculoActual.obtenerPrecio());
                jugador.descontarDinero(vehiculoActual.obtenerPrecio());
                try {
                    jugador.agregarVehiculo(vehiculoActual);
                    iterador.eliminar();
                } catch (ExcepcionGaraje e) {
                    iterador.eliminar();
                    throw e;
                }
                encontrado = true;
            } else iterador.siguiente();
        }

        if (!encontrado) throw new ExcepcionConcesionario("El vehículo '" + nombreExacto + "' no existe en el concesionario.");
    }
}