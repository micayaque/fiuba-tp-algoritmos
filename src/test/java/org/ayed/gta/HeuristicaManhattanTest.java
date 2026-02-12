package org.ayed.gta.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HeuristicaManhattanTest {

    @Test
    void calcularPuntaje_distanciaCorrecta() {
        HeuristicaManhattan heuristica = new HeuristicaManhattan();
        Coordenada c1 = new Coordenada(0, 0);
        Coordenada c2 = new Coordenada(3, 4);

        assertEquals(7, heuristica.calcularPuntaje(c1, c2));
    }

    @Test
    void calcularPuntaje_mismoPuntoEsCero() {
        HeuristicaManhattan heuristica = new HeuristicaManhattan();
        Coordenada c = new Coordenada(5, 5);
        assertEquals(0, heuristica.calcularPuntaje(c, c));
    }
}