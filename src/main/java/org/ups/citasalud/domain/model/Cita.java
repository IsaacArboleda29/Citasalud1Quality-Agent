package org.ups.citasalud.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record Cita(UUID id, UUID pacienteId, UUID franjaHorariaId, EstadoCita estado, LocalDateTime creadaEn) {

    public Cita {
        if (id == null || pacienteId == null || franjaHorariaId == null || estado == null || creadaEn == null) {
            throw new IllegalArgumentException("Todos los campos de la cita son obligatorios");
        }
    }

    /** FR-003/FR-004: crea una cita confirmada en el instante {@code ahora}. */
    public static Cita confirmar(UUID id, UUID pacienteId, UUID franjaHorariaId, LocalDateTime ahora) {
        return new Cita(id, pacienteId, franjaHorariaId, EstadoCita.CONFIRMADA, ahora);
    }
}
