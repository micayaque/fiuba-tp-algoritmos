package org.ayed.gta;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.ayed.gta.modelado.Moto;
import org.ayed.gta.util.TipoVehiculo;

class MotoTest {

    private Moto moto;

    @BeforeEach
    void setUp() {
        moto = new Moto("MotoTest", 7000, 30, 450, 160, "MarcaMoto");
    }

    @Test
    void Moto_constructor_instanciaCorrecta() {
        assertEquals("MotoTest", moto.obtenerNombre());
        assertEquals(7000, moto.obtenerPrecio());
        assertEquals(30, moto.obtenerCapacidadGasolina());
        assertEquals(450, moto.obtenerKilometraje());
        assertEquals(160, moto.obtenerVelocidadMaxima());
        assertEquals("MarcaMoto", moto.obtenerMarca());
        assertEquals(TipoVehiculo.MOTO, moto.obtenerTipo());

        assertEquals(30.0, moto.obtenerGasolinaActual(), "La moto debe nacer con el tanque lleno");
    }

    @Test
    void Moto_getCantidadRuedas_devuelveDos() {
        assertEquals(2, moto.obtenerCantidadRuedas());
    }

    @Test
    void Moto_obtenerCostoMantenimiento_conCeroKm() {
        Moto moto0km = new Moto("Moto0", 7000, 30, 0, 160, "MarcaX");
        assertEquals(90, moto0km.obtenerCostoMantenimiento());
    }

    @Test
    void Moto_obtenerCostoMantenimiento_conMenosDeQuinientosKm() {
        Moto motoBajoKm = new Moto("MotoBajo", 7000, 30, 499, 160, "MarcaX");
        assertEquals(90, motoBajoKm.obtenerCostoMantenimiento());
    }

    @Test
    void Moto_obtenerCostoMantenimiento_conMasDeQuinientosKm() {
        Moto motoMedioKm = new Moto("MotoMedio", 7000, 30, 999, 160, "MarcaX");
        assertEquals(100, motoMedioKm.obtenerCostoMantenimiento());
    }

    @Test
    void Moto_obtenerCostoMantenimiento_conMultiploDeQuinientosKm() {
        Moto motoAltoKm = new Moto("MotoAlto", 7000, 30, 1000, 160, "MarcaX");
        assertEquals(110, motoAltoKm.obtenerCostoMantenimiento());
    }

    @Test
    void Moto_avanzar_consumeGasolinaCorrectamente() {
        moto.establecerGasolinaActual(10.0);
        moto.avanzar();
        assertEquals(9.0, moto.obtenerGasolinaActual(), 0.001);
    }

    @Test
    void Moto_infoExportar_generaCSVCorrecto() {
        Moto motoExport = new Moto("MotoExport", 5000, 20, 100.0, 150, "MarcaM");
        motoExport.establecerGasolinaActual(10.5);

        String csv = motoExport.infoExportar();

        // Formato esperado: NOMBRE, PRECIO, TIPO, RUEDAS, CAPACIDAD, KM, VEL_MAX, MARCA, GAS_ACTUAL
        String esperado = "MotoExport, 5000, MOTO, 2, 20, 100.0, 150.0, MarcaM, 10.5\n";
        
        assertEquals(esperado, csv, "El CSV de la moto debe tener el tipo MOTO y 2 ruedas");
    }

    @Test
    void Moto_getters_verificarTipoYMarca() {
        assertEquals(org.ayed.gta.util.TipoVehiculo.MOTO, moto.obtenerTipo());
        assertEquals("MarcaMoto", moto.obtenerMarca());
    }
}