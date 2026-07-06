package org.ups.citasalud.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "cita")
public class CitaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "paciente_id", nullable = false)
    private UUID pacienteId;

    @Column(name = "franja_horaria_id", nullable = false)
    private UUID franjaHorariaId;

    @Column(nullable = false)
    private String estado;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    protected CitaJpaEntity() {
        // requerido por JPA
    }

    public CitaJpaEntity(UUID id, UUID pacienteId, UUID franjaHorariaId, String estado, LocalDateTime creadaEn) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.franjaHorariaId = franjaHorariaId;
        this.estado = estado;
        this.creadaEn = creadaEn;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPacienteId() {
        return pacienteId;
    }

    public UUID getFranjaHorariaId() {
        return franjaHorariaId;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }
}
