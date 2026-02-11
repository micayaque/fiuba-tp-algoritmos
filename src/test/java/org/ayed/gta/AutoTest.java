package org.ayed.gta;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.ayed.gta.modelado.Auto;

class AutoTest {

    private Auto auto;

    @BeforeEach
    void setUp() {
        auto = new Auto("AutoTest", 50000, 60, 1500, 240, "MarcaX");
    }

    @Test
    void Auto_constructor_instanciaCorrecta() {
        assertEquals("AutoTest", auto.obtenerNombre());
        assertEquals(50000, auto.obtenerPrecio());
        assertEquals(60, auto.obtenerCapacidadGasolina());
        assertEquals(1500, auto.obtenerKilometraje());
        assertEquals(240, auto.obtenerVelocidadMaxima());
        
        assertEquals(60, auto.obtenerGasolinaActual(), "El auto nuevo debería tener el tanque lleno");
    }

    @Test
    void Auto_getCantidadRuedas_devuelveCuatro() {
        assertEquals(4, auto.obtenerCantidadRuedas());
    }

    @Test
    void Auto_obtenerCostoMantenimiento_conCeroKm() {
        Auto auto0km = new Auto("Auto0km", 50000, 60, 0, 240, "MarcaZ");
        assertEquals(260, auto0km.obtenerCostoMantenimiento());
    }

    @Test
    void Auto_obtenerCostoMantenimiento_conMenosDeMilKm() {
        Auto autoBajoKm = new Auto("AutoBajo", 50000, 60, 999.5, 240, "MarcaA");
        assertEquals(260, autoBajoKm.obtenerCostoMantenimiento());
    }

    @Test
    void Auto_obtenerCostoMantenimiento_conMasDeMilKm() {
        Auto autoMedioKm = new Auto("AutoMedio", 50000, 60, 1999, 240, "MarcaB");
        assertEquals(270, autoMedioKm.obtenerCostoMantenimiento());
    }

    @Test
    void Auto_obtenerCostoMantenimiento_conMultiploDeMilKm() {
        Auto autoAltoKm = new Auto("AutoAlto", 50000, 60, 3000, 240, "MarcaC");
        assertEquals(290, autoAltoKm.obtenerCostoMantenimiento());
    }

    @Test
    void Auto_cargarTanque_cantidadEspecifica() {
        auto.establecerGasolinaActual(20);
        
        double cargado = auto.cargarTanque(20.5);
        
        assertEquals(20.5, cargado, 0.001);
        assertEquals(40.5, auto.obtenerGasolinaActual(), 0.001);
    }

    @Test
    void Auto_cargarTanque_noPuedeSobrepasarCapacidad() {
        auto.establecerGasolinaActual(10); 
        
        double cargado = auto.cargarTanque(100);
        
        assertEquals(50.0, cargado, 0.001, "Debería cargar solo el espacio disponible");
        assertEquals(60.0, auto.obtenerGasolinaActual(), 0.001, "El tanque no debe superar el máximo");
    }

    @Test
    void Auto_cargarTanque_parcialmenteLleno() {
        auto.establecerGasolinaActual(50);
        
        double cargado = auto.cargarTanque(30);
        
        assertEquals(10.0, cargado, 0.001);
        assertEquals(60.0, auto.obtenerGasolinaActual(), 0.001);
    }

    @Test
    void Auto_cargarTanqueCompleto_desdeCero() {
        auto.establecerGasolinaActual(0);
        
        double cargado = auto.cargarTanqueCompleto();
        
        assertEquals(60.0, cargado, 0.001);
        assertEquals(60.0, auto.obtenerGasolinaActual(), 0.001);
    }

    @Test
    void Auto_cargarTanqueCompleto_desdeParcial() {
        auto.establecerGasolinaActual(15.5);
        
        double cargado = auto.cargarTanqueCompleto();
        
        assertEquals(44.5, cargado, 0.001);
        assertEquals(60.0, auto.obtenerGasolinaActual(), 0.001);
    }

    @Test
    void Auto_avanzar_consumeGasolinaYAumentaKilometraje() {
        auto.establecerGasolinaActual(20.0);
        double kilometrajeInicial = auto.obtenerKilometraje();
        
        auto.avanzar();

        assertEquals(19.0, auto.obtenerGasolinaActual(), 0.001, "Debe consumir 1L por movimiento");
        assertEquals(kilometrajeInicial + 1.0, auto.obtenerKilometraje(), 0.001, "Debe aumentar 1km por movimiento");
    }

    @Test
    void Auto_infoExportar_formatoCSVCorrecto() {
        Auto autoTest = new Auto("TestExport", 1000, 50, 100.5, 200, "MarcaX");
        autoTest.establecerGasolinaActual(25.5);

        String csv = autoTest.infoExportar();

        // Formato esperado: NOMBRE, PRECIO, TIPO, RUEDAS, CAPACIDAD, KM, VEL_MAX, MARCA, GAS_ACTUAL
        String esperado = "TestExport, 1000, AUTO, 4, 50, 100.5, 200.0, MarcaX, 25.5\n";
        
        assertEquals(esperado, csv, "El formato CSV generado no es el esperado");
    }

    @Test
    void Auto_getters_valoresCorrectos() {
        assertEquals("MarcaX", auto.obtenerMarca());
        assertEquals(240, auto.obtenerVelocidadMaxima());
        assertEquals(org.ayed.gta.util.TipoVehiculo.AUTO, auto.obtenerTipo());
    }
}