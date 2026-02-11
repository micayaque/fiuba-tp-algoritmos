package org.ayed.gta.util;

import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class MapaTest {

    @Test
    void existeCamino_detectaMapaImposible() throws IOException {
        File f = new File("mapas/imposible.txt");
        FileWriter fw = new FileWriter(f);
        fw.write("3 3\n1 0 1\n0 0 0\n1 0 1"); // Edificios bloquean todo el centro
        fw.close();

        Mapa mapa = new Mapa("mapas/imposible.txt");
        // Seteamos inicio en (0,0) y destino en (2,2) manualmente para el test
        mapa.establecerCasillero(0, 0, TipoCasillero.INICIO);
        mapa.establecerCasillero(2, 2, TipoCasillero.DESTINO);

        assertFalse(mapa.existeCamino(), "No debería haber camino en un mapa bloqueado");
    }

    @Test
    void generarMapaValido_creaMapaJugable() throws IOException {
        // Mapa con muchos edificios pero un pasillo
        File f = new File("mapas/pasillo.txt");
        FileWriter fw = new FileWriter(f);
        fw.write("3 3\n1 1 1\n0 0 0\n1 1 1"); 
        fw.close();

        Mapa mapa = new Mapa("mapas/pasillo.txt");
        mapa.generarMapaValido();

        assertTrue(mapa.existeCamino());
        assertNotEquals(TipoCasillero.EDIFICIO, mapa.obtenerCasillero(mapa.obtenerFilaInicio(), mapa.obtenerColInicio()));
    }
}