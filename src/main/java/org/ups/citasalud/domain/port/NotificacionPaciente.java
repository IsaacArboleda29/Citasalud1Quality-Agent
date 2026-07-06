package org.ups.citasalud.domain.port;

import org.ups.citasalud.domain.model.Cita;

/**
 * Puerto de dominio (Dependency Inversion, Principio I) para notificar al paciente.
 * FR-005: la implementacion NO debe revertir ni bloquear la cita si la notificacion falla
 * (ver research.md #2 y Assumptions de spec.md).
 */
public interface NotificacionPaciente {

    void notificarConfirmacion(Cita cita);
}
