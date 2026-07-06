package org.ups.citasalud.interfaces.rest;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.FranjaHoraria;

/**
 * Mapeo DTO (contrato OpenAPI generado) <-> dominio (Clean Architecture, Principio I).
 * NOTA: para esta version del generador, {@code format: time} se mapea a {@code String}
 * (ISO-8601, p. ej. "08:00:00") y {@code format: date-time} a {@link OffsetDateTime}; el
 * dominio usa {@code LocalTime}/{@code LocalDateTime} (sin zona horaria), por lo que aqui se
 * convierte explicitamente usando UTC como zona de referencia para el transporte.
 */
public final class CitaDtoMapper {

    private CitaDtoMapper() {
    }

    public static org.ups.citasalud.interfaces.rest.generated.model.FranjaHoraria toDto(FranjaHoraria franja) {
        return new org.ups.citasalud.interfaces.rest.generated.model.FranjaHoraria()
                .id(franja.id())
                .medicoId(franja.medicoId())
                .fecha(franja.fecha())
                .horaInicio(franja.horaInicio().toString())
                .horaFin(franja.horaFin().toString())
                .estado(org.ups.citasalud.interfaces.rest.generated.model.FranjaHoraria.EstadoEnum
                        .valueOf(franja.estado().name()));
    }

    public static org.ups.citasalud.interfaces.rest.generated.model.Cita toDto(Cita cita) {
        return new org.ups.citasalud.interfaces.rest.generated.model.Cita()
                .id(cita.id())
                .pacienteId(cita.pacienteId())
                .franjaHorariaId(cita.franjaHorariaId())
                .estado(org.ups.citasalud.interfaces.rest.generated.model.Cita.EstadoEnum
                        .valueOf(cita.estado().name()))
                .creadaEn(OffsetDateTime.of(cita.creadaEn(), ZoneOffset.UTC));
    }
}
