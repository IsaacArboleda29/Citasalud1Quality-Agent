package org.ups.citasalud.domain.port;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.FranjaHoraria;
import org.ups.citasalud.domain.model.FranjaNoDisponibleException;

/** Puerto de dominio (Dependency Inversion, Principio I) para consultar y reservar franjas/citas. */
public interface CitaRepository {

    List<FranjaHoraria> buscarFranjasDisponibles(UUID medicoId, LocalDate fecha);

    Optional<FranjaHoraria> buscarFranjaPorId(UUID franjaHorariaId);

    /**
     * Confirma la reserva de forma atomica: transiciona la franja a OCUPADA y crea la cita
     * en una unica operacion. Lanza {@link FranjaNoDisponibleException} si, en el momento de
     * la confirmacion, la franja ya no estaba DISPONIBLE (FR-006).
     */
    Cita confirmarReserva(UUID franjaHorariaId, UUID pacienteId, LocalDateTime ahora);
}
