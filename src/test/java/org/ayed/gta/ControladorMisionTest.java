package org.ayed.gta.partida;

import org.ayed.gta.modelado.Jugador;
import org.junit.jupiter.api.Test;
import java.util.Scanner;
import static org.junit.jupiter.api.Assertions.*;

public class ControladorMisionTest {

    @Test
    void testMisionCompletaSimulada() {
        String inputSimulado = "1\n1\nC\n";
        Scanner scannerMock = new Scanner(inputSimulado);

        ControladorMision controlador = new ControladorMision(scannerMock);
        Jugador jugador = new Jugador("Tester");
        
        if (jugador.obtenerListaVehiculos().tamanio() > 0) {
            jugador.obtenerListaVehiculos().dato(0).cargarTanqueCompleto();
        }

        boolean seJugo = controlador.procesarDiaDeMision(jugador);
        assertTrue(seJugo, "La misión debió procesarse correctamente.");
    }

    @Test
    void testVehiculoSinGasolinaNoIniciaMision() {
        String inputSimulado = "1\n1\n"; 
        Scanner scannerMock = new Scanner(inputSimulado);
        
        ControladorMision controlador = new ControladorMision(scannerMock);
        Jugador jugador = new Jugador("Tester");
        
        if (jugador.obtenerListaVehiculos().tamanio() > 0) {
            jugador.obtenerListaVehiculos().dato(0).establecerGasolinaActual(0);
        }

        boolean seJugo = controlador.procesarDiaDeMision(jugador);

        assertTrue(seJugo); 
        assertEquals(0.0, jugador.obtenerListaVehiculos().dato(0).obtenerGasolinaActual());
    }
}