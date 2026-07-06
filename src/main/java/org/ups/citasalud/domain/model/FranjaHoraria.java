package org.ups.citasalud.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public final class FranjaHoraria {

    private final UUID id;
    private final UUID medicoId;
    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private EstadoFranja estado;

    public FranjaHoraria(UUID id, UUID medicoId, LocalDate fecha, LocalTime horaInicio,
                          LocalTime horaFin, EstadoFranja estado) {
        if (id == null || medicoId == null || fecha == null || horaInicio == null
                || horaFin == null || estado == null) {
            throw new IllegalArgumentException("Todos los campos de la franja horaria son obligatorios");
        }
        if (!horaInicio.isBefore(horaFin)) {
            throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de fin");
        }
        this.id = id;
        this.medicoId = medicoId;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.estado = estado;
    }

    public UUID id() {
        return id;
    }

    public UUID medicoId() {
        return medicoId;
    }

    public LocalDate fecha() {
        return fecha;
    }

    public LocalTime horaInicio() {
        return horaInicio;
    }

    public LocalTime horaFin() {
        return horaFin;
    }

    public EstadoFranja estado() {
        return estado;
    }

    public boolean estaDisponible() {
        return estado == EstadoFranja.DISPONIBLE;
    }

    /** FR-008: una franja solo es vigente si su inicio aun no ha ocurrido respecto a {@code ahora}. */
    public boolean estaVigente(LocalDateTime ahora) {
        return LocalDateTime.of(fecha, horaInicio).isAfter(ahora);
    }

    /** FR-006/FR-004: transiciona la franja a OCUPADA; lanza si ya estaba OCUPADA. */
    public void ocupar() {
        if (!estaDisponible()) {
            throw new FranjaNoDisponibleException(id);
        }
        this.estado = EstadoFranja.OCUPADA;
    }
}
