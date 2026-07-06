package org.ups.citasalud.unit.infrastructure.notificacion;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.infrastructure.notificacion.WhatsappNotificacionAdapter;
import org.ups.citasalud.infrastructure.persistence.PacienteJpaEntity;
import org.ups.citasalud.infrastructure.persistence.PacienteJpaRepository;

@ExtendWith(MockitoExtension.class)
class WhatsappNotificacionAdapterTest {

    @Mock
    private PacienteJpaRepository pacienteJpaRepository;

    @Test
    void dadoUnPacienteExistente_cuandoSeNotifica_entoncesNoLanzaExcepcion() {
        UUID pacienteId = UUID.randomUUID();
        Cita cita = Cita.confirmar(UUID.randomUUID(), pacienteId, UUID.randomUUID(), LocalDateTime.now());
        when(pacienteJpaRepository.findById(pacienteId))
                .thenReturn(Optional.of(new PacienteJpaEntity(pacienteId, "+573001112233")));
        WhatsappNotificacionAdapter adapter = new WhatsappNotificacionAdapter(pacienteJpaRepository);

        assertThatCode(() -> adapter.notificarConfirmacion(cita)).doesNotThrowAnyException();
    }

    @Test
    void dadoUnPacienteInexistente_cuandoSeNotifica_entoncesNoPropagaExcepcion() {
        UUID pacienteId = UUID.randomUUID();
        Cita cita = Cita.confirmar(UUID.randomUUID(), pacienteId, UUID.randomUUID(), LocalDateTime.now());
        when(pacienteJpaRepository.findById(pacienteId)).thenReturn(Optional.empty());
        WhatsappNotificacionAdapter adapter = new WhatsappNotificacionAdapter(pacienteJpaRepository);

        assertThatCode(() -> adapter.notificarConfirmacion(cita)).doesNotThrowAnyException();
    }
}
