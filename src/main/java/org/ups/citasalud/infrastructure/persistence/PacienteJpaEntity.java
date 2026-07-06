package org.ups.citasalud.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "paciente")
public class PacienteJpaEntity {

    @Id
    private UUID id;

    @Column(name = "numero_whatsapp", nullable = false)
    private String numeroWhatsapp;

    protected PacienteJpaEntity() {
        // requerido por JPA
    }

    public PacienteJpaEntity(UUID id, String numeroWhatsapp) {
        this.id = id;
        this.numeroWhatsapp = numeroWhatsapp;
    }

    public UUID getId() {
        return id;
    }

    public String getNumeroWhatsapp() {
        return numeroWhatsapp;
    }
}
