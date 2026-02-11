package org.ayed.gta;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.ayed.gta.modelado.Exotico;
import org.ayed.gta.util.TipoVehiculo;

class ExoticoTest {

    private Exotico exotico;

    @BeforeEach
    void setUp() {
        exotico = new Exotico("ExoticoTest", 750000, 70, 50, 343, 6, "MarcaExotica");
    }

    @Test
    void Exotico_constructor_instanciaCorrecta() {
        assertEquals("ExoticoTest", exotico.obtenerNombre());
        assertEquals(750000, exotico.obtenerPrecio());
        assertEquals(70, exotico.obtenerCapacidadGasolina());
        assertEquals(50, exotico.obtenerKilometraje());
        assertEquals(343, exotico.obtenerVelocidadMaxima());
        assertEquals(6, exotico.obtenerCantidadRuedas());
        assertEquals("MarcaExotica", exotico.obtenerMarca());
        assertEquals(TipoVehiculo.EXOTICO, exotico.obtenerTipo());
        
        assertEquals(70.0, exotico.obtenerGasolinaActual(), "El exótico debe nacer con el tanque lleno");
    }

    @Test
    void Exotico_costoMantenimiento_tresRuedas() {
        Exotico trike = new Exotico("Trike", 100, 10, 0, 30, 3, "MarcaX");
        assertEquals(170, trike.obtenerCostoMantenimiento());
    }

    @Test
    void Exotico_costoMantenimiento_seisRuedas() {
        assertEquals(380, exotico.obtenerCostoMantenimiento());
    }

    @Test
    void Exotico_costoMantenimiento_esIndependienteDelKilometraje() {
        Exotico e1 = new Exotico("E1", 100, 50, 0, 100, 4, "X");
        Exotico e2 = new Exotico("E2", 100, 50, 999999, 100, 4, "X");

        assertEquals(e1.obtenerCostoMantenimiento(), e2.obtenerCostoMantenimiento(), "El kilometraje no debe afectar el costo en exóticos");
    }

    @Test
    void Exotico_infoExportar_generaCSVCorrecto() {
        Exotico e = new Exotico("Batimovil", 999, 100, 500.5, 300, 4, "Wayne");
        e.establecerGasolinaActual(50.0);

        String csv = e.infoExportar();

        // Formato: NOMBRE, PRECIO, TIPO, RUEDAS, CAPACIDAD, KM, VEL_MAX, MARCA, GAS_ACTUAL
        String esperado = "Batimovil, 999, EXOTICO, 4, 100, 500.5, 300.0, Wayne, 50.0\n";
        
        assertEquals(esperado, csv, "El CSV debe contener el tipo EXOTICO y la cantidad correcta de ruedas");
    }
}