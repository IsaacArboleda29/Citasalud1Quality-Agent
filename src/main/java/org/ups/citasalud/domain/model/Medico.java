package org.ups.citasalud.domain.model;

import java.util.UUID;

public record Medico(UUID id, String especialidad) {

    public Medico {
        if (id == null) {
            throw new IllegalArgumentException("El id del medico es obligatorio");
        }
        if (especialidad == null || especialidad.isBlank()) {
            throw new IllegalArgumentException("La especialidad del medico es obligatoria");
        }
    }
}
