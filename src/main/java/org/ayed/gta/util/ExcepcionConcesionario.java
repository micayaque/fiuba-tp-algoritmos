package org.ayed.gta.util;

import org.ayed.gta.modelado.Concesionario;

public class ExcepcionConcesionario extends RuntimeException {
    
    /**
     * Constructor de ExcepcionConcesionario.
     * Esta clase es para el uso exclusivo de Concesionario.
     *
     * @param mensaje Mensaje descriptivo del error.
     * @see Concesionario
     */
    public ExcepcionConcesionario(String mensaje) {
        super(mensaje);
    }
}