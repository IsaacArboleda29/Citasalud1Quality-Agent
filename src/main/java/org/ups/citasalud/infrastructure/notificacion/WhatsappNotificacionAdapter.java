package org.ups.citasalud.infrastructure.notificacion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.port.NotificacionPaciente;
import org.ups.citasalud.infrastructure.persistence.PacienteJpaRepository;

/**
 * Adaptador que implementa el puerto {@link NotificacionPaciente} encolando el envio de la
 * confirmacion hacia el proveedor de mensajeria WhatsApp (research.md #2). El envio se realiza
 * de forma desacoplada: cualquier fallo se registra pero NUNCA se propaga, ya que la cita
 * (FR-004) ya quedo confirmada de forma durable antes de invocar este adaptador (FR-005,
 * Assumptions de spec.md).
 */
@Component
public class WhatsappNotificacionAdapter implements NotificacionPaciente {

    private static final Logger log = LoggerFactory.getLogger(WhatsappNotificacionAdapter.class);

    private final PacienteJpaRepository pacienteJpaRepository;

    public WhatsappNotificacionAdapter(PacienteJpaRepository pacienteJpaRepository) {
        this.pacienteJpaRepository = pacienteJpaRepository;
    }

    @Override
    public void notificarConfirmacion(Cita cita) {
        try {
            String numeroWhatsapp = pacienteJpaRepository.findById(cita.pacienteId())
                    .map(paciente -> paciente.getNumeroWhatsapp())
                    .orElseThrow(() -> new IllegalStateException("Paciente no encontrado: " + cita.pacienteId()));

            log.info("Encolando confirmacion WhatsApp: citaId={}, pacienteId={}, numeroWhatsapp={}",
                    cita.id(), cita.pacienteId(), numeroWhatsapp);
            // NOTA: la integracion real con el proveedor de mensajeria (WhatsApp Business API /
            // Meta Cloud API) se conecta aqui; por ahora se encola/registra el intento.
        } catch (Exception ex) {
            log.error("Fallo al encolar la confirmacion WhatsApp para la cita {}: {}",
                    cita.id(), ex.getMessage(), ex);
        }
    }
}
