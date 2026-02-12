package org.ayed.gta;

import org.ayed.gta.modelado.Concesionario;
import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.gta.util.ExcepcionConcesionario;
import org.ayed.gta.util.ExcepcionJugador;
import org.ayed.tda.lista.Lista;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConcesionarioTest {

    private Concesionario concesionario;
    private Jugador jugador;

    @BeforeEach
    void setUp() {
        concesionario = new Concesionario();
        jugador = new Jugador("Comprador");
        jugador.agregarDinero(1000000); 
    }

    @Test
    void buscarPorNombre_encuentraMultiplesResultados() {
        Lista<Vehiculo> resultados = concesionario.buscarPorNombre("Peugeot 30");

        assertEquals(2, resultados.tamanio());
        assertEquals("Peugeot 306", resultados.dato(0).obtenerNombre());
        assertEquals("Peugeot 308", resultados.dato(1).obtenerNombre());
    }

    @Test
    void buscarPorNombre_encuentraUnResultadoExacto() {
        Lista<Vehiculo> resultados = concesionario.buscarPorNombre("Karin Sultan");
        assertEquals(1, resultados.tamanio());
        assertEquals("Karin Sultan", resultados.dato(0).obtenerNombre());
    }

    @Test
    void buscarPorNombre_noEncuentraSiNoEmpiezaConElTexto() {
        Lista<Vehiculo> resultados = concesionario.buscarPorNombre("Ferrari");
        assertEquals(0, resultados.tamanio());
        assertTrue(resultados.vacio());
    }

    @Test
    void buscarPorNombre_noEncuentraSiNoExiste() {
        Lista<Vehiculo> resultados = concesionario.buscarPorNombre("Banshee");
        assertEquals(0, resultados.tamanio());
    }

    @Test
    void buscarPorNombre_noEsSensibleAMayusculas() {
        Lista<Vehiculo> resultados = concesionario.buscarPorNombre("peugeot");
        assertEquals(2, resultados.tamanio());
    }

    @Test
    void buscarPorMarca_encuentraMultiplesResultados() {
        Lista<Vehiculo> resultados = concesionario.buscarPorMarca("Pegassi");
        assertEquals(2, resultados.tamanio());
    }

    @Test
    void buscarPorMarca_encuentraUnResultado() {
        Lista<Vehiculo> resultados = concesionario.buscarPorMarca("Vapid");
        assertEquals(1, resultados.tamanio());
        assertEquals("Vapid Dominator", resultados.dato(0).obtenerNombre());
    }

    @Test
    void buscarPorMarca_noEncuentraSiNoExiste() {
        Lista<Vehiculo> resultados = concesionario.buscarPorMarca("Grotti");
        assertEquals(0, resultados.tamanio());
    }

    @Test
    void venderVehiculo_compraExitosa() {
        String autoDeseado = "Karin Sultan"; 
        
        int cantidadInicial = jugador.obtenerListaVehiculos().tamanio();
        
        assertDoesNotThrow(() -> concesionario.venderVehiculoAJugador(jugador, autoDeseado));

        assertEquals(cantidadInicial + 1, jugador.obtenerListaVehiculos().tamanio());
        
        Vehiculo ultimoVehiculo = jugador.obtenerListaVehiculos().dato(cantidadInicial); 
        assertEquals(autoDeseado, ultimoVehiculo.obtenerNombre());
        
        Lista<Vehiculo> busqueda = concesionario.buscarPorNombre(autoDeseado);
        assertEquals(0, busqueda.tamanio(), "El vehículo vendido no debería estar en el stock");
    }

    @Test
    void venderVehiculo_fallaSinDinero() {
        Jugador jugadorPobre = new Jugador("Pobre");
        jugadorPobre.descontarDinero(jugadorPobre.obtenerDinero());
        
        int cantidadInicial = jugadorPobre.obtenerListaVehiculos().tamanio();

        ExcepcionJugador ex = assertThrows(ExcepcionJugador.class, () -> 
            concesionario.venderVehiculoAJugador(jugadorPobre, "Karin Sultan")
        );
        
        assertTrue(ex.getMessage().contains("No tenés dinero"));
        
        assertEquals(cantidadInicial, jugadorPobre.obtenerListaVehiculos().tamanio());
    }

    @Test
    void venderVehiculo_fallaSiNoExiste() {
        assertThrows(ExcepcionConcesionario.class, () -> 
            concesionario.venderVehiculoAJugador(jugador, "Auto Fantasma")
        );
    }
}