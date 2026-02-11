package org.ayed.gta;

import static org.junit.jupiter.api.Assertions.*;

import org.ayed.gta.modelado.Auto;
import org.ayed.gta.modelado.Garaje;
import org.ayed.gta.modelado.Jugador;
import org.ayed.gta.modelado.Moto;
import org.ayed.gta.modelado.Vehiculo;
import org.ayed.gta.util.ExcepcionGaraje;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GarajeTest {

    private Garaje garaje;
    private Vehiculo auto;
    private Vehiculo moto;

    @BeforeEach
    void setUp() {
        garaje = new Garaje();
        auto = new Auto("Auto1", 10000, 50, 0, 200, "MarcaAuto");
        moto = new Moto("Moto1", 5000, 20, 0, 150, "MarcaMoto");
    }

    @Test
    void Garaje_agregar_auto_aumentaTamanio() {
        garaje.agregarVehiculo(auto);
        assertEquals(1, garaje.obtenerTamanio());
    }

    @Test
    void Garaje_agregar_moto_aumentaTamanio() {
        garaje.agregarVehiculo(moto);
        assertEquals(1, garaje.obtenerTamanio());
    }

    @Test
    void Garaje_eliminar_vehiculo_existente() {
        garaje.agregarVehiculo(auto);
        
        assertDoesNotThrow(() -> garaje.eliminarVehiculo("Auto1"));
        assertEquals(0, garaje.obtenerTamanio());
    }

    @Test
    void Garaje_no_puede_eliminar_vehiculo_no_existente() {
        assertThrows(ExcepcionGaraje.class, () -> garaje.eliminarVehiculo("Fantasma"));
    }

    @Test
    void Garaje_agregar_creditos() {
        garaje.agregarCreditos(100);
        assertEquals(100, garaje.getCreditos());
    }

    @Test
    void Garaje_no_puede_agregar_creditos_negativos() {
        assertThrows(ExcepcionGaraje.class, () -> garaje.agregarCreditos(-1));
    }

    @Test
    void Garaje_mejorar_con_creditos_suficientes() {
        garaje.agregarCreditos(100);
        int capacidadInicial = garaje.getCapacidad();
        
        garaje.mejorarGaraje();
        
        assertEquals(capacidadInicial + 1, garaje.getCapacidad());
        assertEquals(50, garaje.getCreditos());
    }

    @Test
    void Garaje_zona_de_espera_funciona() {
        for (int i = 0; i < 5; i++) {
            garaje.agregarVehiculo(new Auto("AutoRelleno" + i, 1000, 50, 0, 100, "Genérico"));
        }
        
        assertThrows(ExcepcionGaraje.class, () -> garaje.agregarVehiculo(auto));
        
        assertEquals(5, garaje.obtenerTamanio());
        
        garaje.agregarCreditos(100);
        garaje.mejorarGaraje();
        
        assertEquals(6, garaje.obtenerTamanio());
        assertEquals("Auto1", garaje.obtenerVehiculos().dato(5).obtenerNombre());
    }

    @Test
    void Garaje_no_puede_mejorar_con_creditos_insuficientes() {
        garaje.agregarCreditos(40);
        assertThrows(ExcepcionGaraje.class, () -> garaje.mejorarGaraje());
    }

    @Test
    void Garaje_valor_total() {
        garaje.agregarVehiculo(auto);
        garaje.agregarVehiculo(moto);
        assertEquals(15000, garaje.obtenerValorTotal());
    }

    @Test
    void Garaje_valor_total_vacio() {
        assertEquals(0, garaje.obtenerValorTotal());
    }

    @Test
    void Garaje_costo_mantenimiento() {
        
        garaje.agregarVehiculo(auto);
        garaje.agregarVehiculo(moto);
        
        assertEquals(330, garaje.obtenerCostoMantenimiento());
    }

    @Test
    void Garaje_cargarGasolina_descuentaDineroYLLenaTanque() {
        Jugador jugador = new Jugador("Tester");
        jugador.descontarDinero(jugador.obtenerDinero()); 
        
        jugador.agregarDinero(1000);
        
        auto.establecerGasolinaActual(0);
        garaje.agregarVehiculo(auto); // Índice 0

        garaje.cargarGasolina(0, 20, jugador);

        assertEquals(20.0, auto.obtenerGasolinaActual(), "El auto debe tener 20L");
        assertEquals(980.0, jugador.obtenerDinero(), "Se debe descontar el dinero exacto");
    }

    @Test
    void Garaje_cargarGasolina_sinDinero_lanzaExcepcion() {
        Jugador jugador = new Jugador("Pobre");
        jugador.descontarDinero(jugador.obtenerDinero()); 
        
        auto.establecerGasolinaActual(0);
        garaje.agregarVehiculo(auto);

        assertThrows(ExcepcionGaraje.class, () -> garaje.cargarGasolina(0, 10, jugador));
    }

    @Test
    void Garaje_cargaMasiva_cargaTodosLosVehiculos() {
        Jugador jugador = new Jugador("Rico");
        jugador.descontarDinero(jugador.obtenerDinero());
        
        jugador.agregarDinero(5000); // Ahora tiene exactamente 5000

        auto.establecerGasolinaActual(0);
        garaje.agregarVehiculo(auto);
        
        moto.establecerGasolinaActual(0);
        garaje.agregarVehiculo(moto);

        garaje.cargaMasiva(jugador);

        assertEquals(50.0, auto.obtenerGasolinaActual());
        assertEquals(20.0, moto.obtenerGasolinaActual());
        assertEquals(4930, jugador.obtenerDinero());
    }

    @Test
    void Garaje_venderVehiculo_eliminaAutoYDaDinero() {
        Jugador jugador = new Jugador("Vendedor");
        jugador.descontarDinero(jugador.obtenerDinero());
        
        garaje.agregarVehiculo(auto); 
        
        garaje.venderVehiculo(0, jugador);

        assertEquals(0, garaje.obtenerTamanio(), "El garaje debe quedar vacío");
        assertEquals(6000.0, jugador.obtenerDinero(), "Debe recibir el 60% del valor");
    }
}