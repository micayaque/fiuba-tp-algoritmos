package org.ayed.gta;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.ayed.gta.modelado.Auto;

class AutoTest {

    private Auto auto;

    @Test
    void Auto_constructor_instanciaCorrecta() {
        auto = new Auto("Auto1", 50000, 60, 1500, 240, "MarcaX");
        
        assertEquals("Auto1", auto.obtenerNombre());
        assertEquals(50000, auto.obtenerPrecio());
        assertEquals(60, auto.obtenerCapacidadGasolina());
        assertEquals(1500, auto.obtenerKilometraje());
        assertEquals(240, auto.obtenerVelocidadMaxima());
        assertEquals(40, auto.obtenerGasolinaActual());
    }

    @Test
    void Auto_getCantidadRuedas_devuelveCuatro() {
        auto = new Auto("Auto2", 50000, 60, 1500, 240, "MarcaY");
        assertEquals(4, auto.obtenerCantidadRuedas());
    }

    @Test
    void Auto_obtenerCostoMantenimiento_conCeroKm() {
        // Costo Ruedas (50*4) + Costo Gasolina (1*60) + Costo KM (0) = 200 + 60 = 260
        auto = new Auto("Auto3", 50000, 60, 0, 240, "MarcaZ");
        assertEquals(260, auto.obtenerCostoMantenimiento());
    }

    @Test
    void Auto_obtenerCostoMantenimiento_conMenosDeMilKm() {
        // Costo Ruedas (200) + Costo Gasolina (60) + Costo KM (0) = 260
        // (999 / 1000) * 10 = 0 * 10 = 0
        auto = new Auto("Auto4", 50000, 60, 999.5, 240, "MarcaA");
        assertEquals(260, auto.obtenerCostoMantenimiento());
    }

    @Test
    void Auto_obtenerCostoMantenimiento_conMasDeMilKm() {
        // Costo Ruedas (200) + Costo Gasolina (60) + Costo KM (1 * 10) = 270
        // (1999 / 1000) * 10 = 1 * 10 = 10
        auto = new Auto("Auto5", 50000, 60, 1999, 240, "MarcaB");
        assertEquals(270, auto.obtenerCostoMantenimiento());
    }

    @Test
    void Auto_obtenerCostoMantenimiento_conMultiploDeMilKm() {
        // Costo Ruedas (200) + Costo Gasolina (60) + Costo KM (3 * 10) = 290
        // (3000 / 1000) * 10 = 3 * 10 = 30
        auto = new Auto("Auto6", 50000, 60, 3000, 240, "MarcaC");
        assertEquals(290, auto.obtenerCostoMantenimiento());
    }

    @Test
    void Auto_cargarTanque_cantidadEspecifica() {
        auto = new Auto("Auto7", 50000, 60, 0, 240, "MarcaD");
        double costo = auto.cargarTanque(20.5);
        assertEquals(20.5, costo);
        assertEquals(60.5, auto.obtenerGasolinaActual());
    }

    @Test
    void Auto_cargarTanque_noPuedeSobrepasarCapacidad() {
        auto = new Auto("Auto8", 50000, 60, 0, 240, "MarcaE");
        double costo = auto.cargarTanque(100);
        assertEquals(20.0, costo);
        assertEquals(60.0, auto.obtenerGasolinaActual());
    }

    @Test
    void Auto_cargarTanque_parcialmenteLleno() {
        auto = new Auto("Auto9", 50000, 60, 0, 240, "MarcaF");
        auto.establecerGasolinaActual(50);
        double costo = auto.cargarTanque(30);
        assertEquals(10.0, costo);
        assertEquals(60.0, auto.obtenerGasolinaActual());
    }

    @Test
    void Auto_cargarTanqueCompleto_desdeCero() {
        auto = new Auto("Auto10", 50000, 60, 0, 240, "MarcaG");
        double costo = auto.cargarTanqueCompleto();
        assertEquals(20.0, costo);
        assertEquals(60.0, auto.obtenerGasolinaActual());
    }

    @Test
    void Auto_cargarTanqueCompleto_desdeParcial() {
        auto = new Auto("Auto11", 50000, 60, 0, 240, "MarcaH");
        auto.establecerGasolinaActual(15.5);
        double costo = auto.cargarTanqueCompleto();
        assertEquals(44.5, costo);
        assertEquals(60.0, auto.obtenerGasolinaActual());
    }   
}