package org.ups.citasalud.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FranjaHorariaJpaRepository extends JpaRepository<FranjaHorariaJpaEntity, UUID> {

    List<FranjaHorariaJpaEntity> findByMedicoIdAndFechaAndEstado(UUID medicoId, LocalDate fecha, String estado);

    /**
     * Actualizacion condicional atomica (research.md #1): solo transiciona la franja a
     * OCUPADA si segue estando DISPONIBLE. Devuelve la cantidad de filas afectadas (0 si
     * ya estaba OCUPADA, evitando dobles reservas concurrentes, FR-006).
     */
    @Modifying
    @Query("update FranjaHorariaJpaEntity f set f.estado = 'OCUPADA' where f.id = :id and f.estado = 'DISPONIBLE'")
    int marcarComoOcupada(@Param("id") UUID id);
}
