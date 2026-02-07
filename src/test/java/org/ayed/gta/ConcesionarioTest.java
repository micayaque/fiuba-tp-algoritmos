package org.ayed.gta;

import org.ayed.gta.modelado.Concesionario;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.tda.lista.Lista;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConcesionarioTest {

    private Concesionario concesionario;

    /**
     * Este método se ejecuta ANTES de cada @Test.
     * Crea un concesionario nuevo y lo carga con los vehículos
     * hardcodeados, asegurando que cada test sea independiente.
     */
    @BeforeEach
    void setUp() {
        concesionario = new Concesionario();
    }

    // --- Tests para buscarPorNombre() ---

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
        Lista<Vehiculo> resultados = concesionario.buscarPorNombre("Sultan");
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

    // --- Tests para buscarPorMarca() ---

    @Test
    void buscarPorMarca_encuentraMultiplesResultados() {
        Lista<Vehiculo> resultados = concesionario.buscarPorMarca("Pegassi");
        
        assertEquals(2, resultados.tamanio());
        assertEquals("Pegassi Zentorno", resultados.dato(0).obtenerNombre());
        assertEquals("Pegassi Bati 801", resultados.dato(1).obtenerNombre());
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

    // --- Tests para comprarVehiculo() ---

    @Test
    void comprarVehiculo_encuentraYDevuelveConNombreExacto() {
        Vehiculo comprado = concesionario.comprarVehiculo("Karin Sultan");
        
        assertNotNull(comprado);
        assertEquals("Karin Sultan", comprado.obtenerNombre());
    }

    @Test
    void comprarVehiculo_noEncuentraConNombreParcial() {
        Vehiculo comprado = concesionario.comprarVehiculo("Karin");
        assertNull(comprado);
    }

    @Test
    void comprarVehiculo_noEncuentraSiNoExiste() {
        Vehiculo comprado = concesionario.comprarVehiculo("Banshee");
        assertNull(comprado);
    }

    @Test
    void comprarVehiculo_eliminaElVehiculoDelInventario() {
        Vehiculo comprado = concesionario.comprarVehiculo("Vapid Dominator");
        assertNotNull(comprado);

        Lista<Vehiculo> resultados = concesionario.buscarPorNombre("Vapid Dominator");

        assertEquals(0, resultados.tamanio());
        assertTrue(resultados.vacio());
        
        Vehiculo compradoDeNuevo = concesionario.comprarVehiculo("Vapid Dominator");
        assertNull(compradoDeNuevo);
    }
}