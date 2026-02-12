package org.ayed.gta.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class GrafoMapaTest {

    private Mapa mapa;

    @BeforeEach
    void setUp() throws IOException {
        File dir = new File("mapas");
        if (!dir.exists()) dir.mkdir();
        File f = new File("mapas/grafo_test.txt");
        FileWriter fw = new FileWriter(f);
        fw.write("2 2\n1 1\n0 1");
        fw.close();
        mapa = new Mapa("mapas/grafo_test.txt");
    }

    @Test
    void construirGrafo_validaVerticesYAristas() {
        GrafoMapa grafoMapa = new GrafoMapa(mapa);
        var grafo = grafoMapa.obtenerGrafo();

        Coordenada calle = new Coordenada(0, 0);
        Coordenada edificio = new Coordenada(1, 0);

        assertTrue(grafo.obtenerAdyacentes(calle) != null, "La calle debe ser un vértice.");
        assertThrows(RuntimeException.class, () -> grafo.obtenerAdyacentes(edificio),
                "El edificio no debe existir en el grafo.");
    }
}