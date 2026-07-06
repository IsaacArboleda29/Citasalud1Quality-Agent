package org.ups.citasalud.domain.model;

import java.util.UUID;

public class FranjaNoDisponibleException extends RuntimeException {

    public FranjaNoDisponibleException(UUID franjaHorariaId) {
        super("La franja horaria " + franjaHorariaId + " ya no esta disponible");
    }
}
