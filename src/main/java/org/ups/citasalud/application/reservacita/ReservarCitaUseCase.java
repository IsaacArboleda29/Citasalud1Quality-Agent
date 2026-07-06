package org.ups.citasalud.application.reservacita;

import java.time.LocalDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.FranjaHoraria;
import org.ups.citasalud.domain.model.FranjaInvalidaException;
import org.ups.citasalud.domain.model.FranjaNoDisponibleException;
import org.ups.citasalud.domain.port.CitaRepository;
import org.ups.citasalud.domain.port.NotificacionPaciente;

/**
 * Caso de uso de la User Story 1 (US-01): reservar una cita sobre una franja horaria
 * disponible, notificando al paciente por WhatsApp tras la confirmación (FR-001 a FR-008).
 */
public class ReservarCitaUseCase {

    private static final Logger log = LoggerFactory.getLogger(ReservarCitaUseCase.class);

    private final CitaRepository citaRepository;
    private final NotificacionPaciente notificacionPaciente;

    public ReservarCitaUseCase(CitaRepository citaRepository, NotificacionPaciente notificacionPaciente) {
        this.citaRepository = citaRepository;
        this.notificacionPaciente = notificacionPaciente;
    }

    public Cita reservar(UUID pacienteId, UUID franjaHorariaId) {
        LocalDateTime ahora = LocalDateTime.now();

        FranjaHoraria franja = citaRepository.buscarFranjaPorId(franjaHorariaId)
                .orElseThrow(() -> new FranjaInvalidaException(franjaHorariaId));

        if (!franja.estaVigente(ahora)) {
            log.warn("Intento de reserva sobre franja invalida/vencida: franjaHorariaId={}, pacienteId={}",
                    franjaHorariaId, pacienteId);
            throw new FranjaInvalidaException(franjaHorariaId);
        }

        Cita cita;
        try {
            cita = citaRepository.confirmarReserva(franjaHorariaId, pacienteId, ahora);
        } catch (FranjaNoDisponibleException ex) {
            log.info("Conflicto de franja ya ocupada: franjaHorariaId={}, pacienteId={}",
                    franjaHorariaId, pacienteId);
            throw ex;
        }

        log.info("Cita confirmada: citaId={}, pacienteId={}, franjaHorariaId={}",
                cita.id(), pacienteId, franjaHorariaId);

        notificacionPaciente.notificarConfirmacion(cita);

        return cita;
    }
}
