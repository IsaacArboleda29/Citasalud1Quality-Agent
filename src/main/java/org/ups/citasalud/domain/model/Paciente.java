package org.ups.citasalud.domain.model;

import java.util.UUID;

public record Paciente(UUID id, String numeroWhatsapp) {

    public Paciente {
        if (id == null) {
            throw new IllegalArgumentException("El id del paciente es obligatorio");
        }
        if (numeroWhatsapp == null || numeroWhatsapp.isBlank()) {
            throw new IllegalArgumentException("El numero de WhatsApp del paciente es obligatorio");
        }
    }
}
