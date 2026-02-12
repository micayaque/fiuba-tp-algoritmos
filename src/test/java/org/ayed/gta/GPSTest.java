package org.ayed.gta.util;

import org.ayed.tda.lista.Lista;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GPSTest {

    @Test
    void obtenerCamino_generaPasosCorrectosEnLineaRecta() {
        Mapa mapa = new Mapa("mapas/ciudad.txt");
        
        mapa.establecerCasillero(0, 0, TipoCasillero.INICIO);
        mapa.establecerCasillero(0, 1, TipoCasillero.CALLE);
        mapa.establecerCasillero(0, 2, TipoCasillero.DESTINO);
        
        GPS gps = new GPS(mapa);
        Lista<String> pasos = gps.obtenerCamino(new Coordenada(0, 0));

        assertFalse(pasos.vacio(), "El GPS debería encontrar un camino");
        assertEquals("DERECHA", pasos.dato(0));
        assertEquals("DERECHA", pasos.dato(1));
    }
}