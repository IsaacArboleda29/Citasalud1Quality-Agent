package org.ups.citasalud.infrastructure.persistence;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.EstadoCita;
import org.ups.citasalud.domain.model.EstadoFranja;
import org.ups.citasalud.domain.model.FranjaHoraria;
import org.ups.citasalud.domain.model.FranjaNoDisponibleException;
import org.ups.citasalud.domain.port.CitaRepository;

/** Adaptador que implementa el puerto {@link CitaRepository} sobre Spring Data JPA. */
@Repository
public class CitaRepositoryJpaAdapter implements CitaRepository {

    private final FranjaHorariaJpaRepository franjaHorariaJpaRepository;
    private final CitaJpaRepository citaJpaRepository;

    public CitaRepositoryJpaAdapter(FranjaHorariaJpaRepository franjaHorariaJpaRepository,
                                     CitaJpaRepository citaJpaRepository) {
        this.franjaHorariaJpaRepository = franjaHorariaJpaRepository;
        this.citaJpaRepository = citaJpaRepository;
    }

    @Override
    public List<FranjaHoraria> buscarFranjasDisponibles(UUID medicoId, LocalDate fecha) {
        return franjaHorariaJpaRepository
                .findByMedicoIdAndFechaAndEstado(medicoId, fecha, EstadoFranja.DISPONIBLE.name())
                .stream()
                .map(CitaRepositoryJpaAdapter::toDomain)
                .toList();
    }

    @Override
    public Optional<FranjaHoraria> buscarFranjaPorId(UUID franjaHorariaId) {
        return franjaHorariaJpaRepository.findById(franjaHorariaId).map(CitaRepositoryJpaAdapter::toDomain);
    }

    @Override
    @Transactional
    public Cita confirmarReserva(UUID franjaHorariaId, UUID pacienteId, LocalDateTime ahora) {
        int filasActualizadas = franjaHorariaJpaRepository.marcarComoOcupada(franjaHorariaId);
        if (filasActualizadas == 0) {
            throw new FranjaNoDisponibleException(franjaHorariaId);
        }

        CitaJpaEntity citaEntity = new CitaJpaEntity(UUID.randomUUID(), pacienteId, franjaHorariaId,
                EstadoCita.CONFIRMADA.name(), ahora);
        citaJpaRepository.save(citaEntity);

        return Cita.confirmar(citaEntity.getId(), pacienteId, franjaHorariaId, ahora);
    }

    private static FranjaHoraria toDomain(FranjaHorariaJpaEntity entity) {
        return new FranjaHoraria(entity.getId(), entity.getMedicoId(), entity.getFecha(),
                entity.getHoraInicio(), entity.getHoraFin(), EstadoFranja.valueOf(entity.getEstado()));
    }
}
