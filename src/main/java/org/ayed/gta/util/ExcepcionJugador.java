package org.ayed.gta.util;

import org.ayed.gta.modelado.Jugador;

public class ExcepcionJugador extends RuntimeException {
    /**
     * Constructor de ExcepcionJugador.
     * Esta clase es para el uso exclusivo de Jugador.
     *
     * @param mensaje Mensaje de error.
     * @see Jugador
     */
    public ExcepcionJugador(String mensaje) {
        super(mensaje);
    }
}