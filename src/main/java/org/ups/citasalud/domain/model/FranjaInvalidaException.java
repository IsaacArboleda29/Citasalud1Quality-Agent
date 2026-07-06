package org.ups.citasalud.domain.model;

import java.util.UUID;

public class FranjaInvalidaException extends RuntimeException {

    public FranjaInvalidaException(UUID franjaHorariaId) {
        super("La franja horaria " + franjaHorariaId + " no existe o ya no esta vigente");
    }
}
