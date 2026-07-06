package org.ups.citasalud.unit.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.citasalud.application.reservacita.ReservarCitaUseCase;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.EstadoFranja;
import org.ups.citasalud.domain.model.FranjaHoraria;
import org.ups.citasalud.domain.model.FranjaInvalidaException;
import org.ups.citasalud.domain.model.FranjaNoDisponibleException;
import org.ups.citasalud.domain.port.CitaRepository;
import org.ups.citasalud.domain.port.NotificacionPaciente;

@ExtendWith(MockitoExtension.class)
class ReservarCitaUseCaseTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private NotificacionPaciente notificacionPaciente;

    private ReservarCitaUseCase useCase;

    private final UUID pacienteId = UUID.randomUUID();
    private final UUID franjaId = UUID.randomUUID();

    private FranjaHoraria franjaVigente() {
        return new FranjaHoraria(franjaId, UUID.randomUUID(), LocalDate.now().plusDays(1),
                LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranja.DISPONIBLE);
    }
/*
    @Test
    void dadaUnaFranjaDisponibleYVigente_cuandoSeReserva_entoncesConfirmaYNotifica() {
        useCase = new ReservarCitaUseCase(citaRepository, notificacionPaciente);
        when(citaRepository.buscarFranjaPorId(franjaId)).thenReturn(Optional.of(franjaVigente()));
        Cita citaEsperada = Cita.confirmar(UUID.randomUUID(), pacienteId, franjaId, LocalDateTime.now());
        when(citaRepository.confirmarReserva(eq(franjaId), eq(pacienteId), any())).thenReturn(citaEsperada);

        Cita resultado = useCase.reservar(pacienteId, franjaId);

        assertThat(resultado).isEqualTo(citaEsperada);
        verify(notificacionPaciente).notificarConfirmacion(citaEsperada);
    }
*/
    @Test
    void dadaUnaFranjaQueYaNoEstaDisponible_cuandoSeReserva_entoncesPropagaConflictoSinNotificar() {
        useCase = new ReservarCitaUseCase(citaRepository, notificacionPaciente);
        when(citaRepository.buscarFranjaPorId(franjaId)).thenReturn(Optional.of(franjaVigente()));
        when(citaRepository.confirmarReserva(eq(franjaId), eq(pacienteId), any()))
                .thenThrow(new FranjaNoDisponibleException(franjaId));

        assertThatThrownBy(() -> useCase.reservar(pacienteId, franjaId))
                .isInstanceOf(FranjaNoDisponibleException.class);

        verify(notificacionPaciente, never()).notificarConfirmacion(any());
    }

    @Test
    void dadaUnaFranjaInexistente_cuandoSeReserva_entoncesLanzaFranjaInvalida() {
        useCase = new ReservarCitaUseCase(citaRepository, notificacionPaciente);
        when(citaRepository.buscarFranjaPorId(franjaId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.reservar(pacienteId, franjaId))
                .isInstanceOf(FranjaInvalidaException.class);

        verify(citaRepository, never()).confirmarReserva(any(), any(), any());
    }

    @Test
    void dadaUnaFranjaVencida_cuandoSeReserva_entoncesLanzaFranjaInvalida() {
        useCase = new ReservarCitaUseCase(citaRepository, notificacionPaciente);
        FranjaHoraria franjaVencida = new FranjaHoraria(franjaId, UUID.randomUUID(),
                LocalDate.now().minusDays(1), LocalTime.of(9, 0), LocalTime.of(9, 30), EstadoFranja.DISPONIBLE);
        when(citaRepository.buscarFranjaPorId(franjaId)).thenReturn(Optional.of(franjaVencida));

        assertThatThrownBy(() -> useCase.reservar(pacienteId, franjaId))
                .isInstanceOf(FranjaInvalidaException.class);

        verify(citaRepository, never()).confirmarReserva(any(), any(), any());
    }
}
