package org.ayed.gta;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.ayed.gta.modelado.Exotico;

class ExoticoTest {

    private Exotico exotico;

    @Test
    void Exotico_constructor_instanciaCorrectaConRuedas() {
        exotico = new Exotico("Exotico1", 750000, 70, 50, 343, 6, "MarcaExotica");
        
        assertEquals("Exotico1", exotico.obtenerNombre());
        assertEquals(750000, exotico.obtenerPrecio());
        assertEquals(70, exotico.obtenerCapacidadGasolina());
        assertEquals(50, exotico.obtenerKilometraje());
        assertEquals(6, exotico.obtenerCantidadRuedas());
    }

    @Test
    void Exotico_getCantidadRuedas_devuelveValorVariable() {
        exotico = new Exotico("Exotico2", 100, 10, 0, 30, 3, "MarcaExotica");
        assertEquals(3, exotico.obtenerCantidadRuedas());
    }

    @Test
    void Exotico_obtenerCostoMantenimiento_costoRuedasGauss() {
        // Ruedas: 3. Costo = (10+20+30) = 60.
        // Suma de Gauss: n*(n+1)/2 * 10  =>  3*(4)/2 * 10 = 6 * 10 = 60
        // Gasolina: 1 * 10 = 10
        // KM Fijo: 100
        // Total = 60 + 10 + 100 = 170
        exotico = new Exotico("Exotico3", 100, 10, 0, 30, 3, "MarcaExotica");
        assertEquals(170, exotico.obtenerCostoMantenimiento());
    }

    @Test
    void Exotico_obtenerCostoMantenimiento_costoFijoKm() {
        // Ruedas (3): 60
        // Gasolina: 10
        // KM Fijo: 100 (No importa el kilometraje, siempre es 100)
        // Total = 60 + 10 + 100 = 170
        exotico = new Exotico("Exotico4", 100, 10, 99999, 30, 3, "MarcaExotica");
        assertEquals(170, exotico.obtenerCostoMantenimiento());
    }
    
    @Test
    void Exotico_obtenerCostoMantenimiento_conSeisRuedas() {
        // Ruedas: 6. Costo = (10+20+30+40+50+60) = 210.
        // Suma de Gauss: n*(n+1)/2 * 10  =>  6*(7)/2 * 10 = 21 * 10 = 210
        // Gasolina: 1 * 70 = 70
        // KM Fijo: 100
        // Total = 210 + 70 + 100 = 380
        exotico = new Exotico("Exotico5", 750000, 70, 50, 343, 6, "MarcaExotica");
        assertEquals(380, exotico.obtenerCostoMantenimiento());
    }
}