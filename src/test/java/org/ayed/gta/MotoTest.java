package org.ayed.gta;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.ayed.gta.modelado.Moto;

class MotoTest {

    private Moto moto;

    @Test
    void Moto_constructor_instanciaCorrecta() {
        moto = new Moto("Moto1", 7000, 30, 450, 160, "MarcaMoto");
        assertEquals("Moto1", moto.obtenerNombre());
        assertEquals(7000, moto.obtenerPrecio());
        assertEquals(30, moto.obtenerCapacidadGasolina());
        assertEquals(450, moto.obtenerKilometraje());
    }

    @Test
    void Moto_getCantidadRuedas_devuelveDos() {
        moto = new Moto("Moto2", 7000, 30, 0, 160, "MarcaMoto");
        assertEquals(2, moto.obtenerCantidadRuedas());
    }

    @Test
    void Moto_obtenerCostoMantenimiento_conCeroKm() {
        // Costo Ruedas (30*2) + Costo Gasolina (1*30) + Costo KM (0) = 60 + 30 = 90
        moto = new Moto("Moto3", 7000, 30, 0, 160, "MarcaMoto");
        assertEquals(90, moto.obtenerCostoMantenimiento());
    }

    @Test
    void Moto_obtenerCostoMantenimiento_conMenosDeQuinientosKm() {
        // Costo Ruedas (60) + Costo Gasolina (30) + Costo KM (0) = 90
        // (499 / 500) * 10 = 0 * 10 = 0
        moto = new Moto("Moto4", 7000, 30, 499, 160, "MarcaMoto");
        assertEquals(90, moto.obtenerCostoMantenimiento());
    }

    @Test
    void Moto_obtenerCostoMantenimiento_conMasDeQuinientosKm() {
        // Costo Ruedas (60) + Costo Gasolina (30) + Costo KM (1 * 10) = 100
        // (999 / 500) * 10 = 1 * 10 = 10
        moto = new Moto("Moto5", 7000, 30, 999, 160, "MarcaMoto");
        assertEquals(100, moto.obtenerCostoMantenimiento());
    }

    @Test
    void Moto_obtenerCostoMantenimiento_conMultiploDeQuinientosKm() {
        // Costo Ruedas (60) + Costo Gasolina (30) + Costo KM (2 * 10) = 110
        // (1000 / 500) * 10 = 2 * 10 = 20
        moto = new Moto("Moto6", 7000, 30, 1000, 160, "MarcaMoto");
        assertEquals(110, moto.obtenerCostoMantenimiento());
    }
}