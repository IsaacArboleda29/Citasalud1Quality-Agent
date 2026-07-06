package org.ups.citasalud.unit.interfaces.rest;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.EstadoFranja;
import org.ups.citasalud.domain.model.FranjaHoraria;
import org.ups.citasalud.interfaces.rest.CitaDtoMapper;

class CitaDtoMapperTest {

    @Test
    void dadaUnaFranjaDeDominio_cuandoSeMapeaADto_entoncesConservaSusCampos() {
        UUID id = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        FranjaHoraria franja = new FranjaHoraria(id, medicoId, LocalDate.of(2026, 7, 10),
                LocalTime.of(8, 0), LocalTime.of(8, 30), EstadoFranja.DISPONIBLE);

        var dto = CitaDtoMapper.toDto(franja);

        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getMedicoId()).isEqualTo(medicoId);
        assertThat(dto.getFecha()).isEqualTo(LocalDate.of(2026, 7, 10));
        assertThat(dto.getHoraInicio()).isEqualTo("08:00");
        assertThat(dto.getHoraFin()).isEqualTo("08:30");
        assertThat(dto.getEstado().getValue()).isEqualTo("DISPONIBLE");
    }

    @Test
    void dadaUnaCitaDeDominio_cuandoSeMapeaADto_entoncesConservaSusCampos() {
        UUID id = UUID.randomUUID();
        UUID pacienteId = UUID.randomUUID();
        UUID franjaHorariaId = UUID.randomUUID();
        Cita cita = Cita.confirmar(id, pacienteId, franjaHorariaId, LocalDateTime.of(2026, 7, 5, 10, 0));

        var dto = CitaDtoMapper.toDto(cita);

        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getPacienteId()).isEqualTo(pacienteId);
        assertThat(dto.getFranjaHorariaId()).isEqualTo(franjaHorariaId);
        assertThat(dto.getEstado().getValue()).isEqualTo("CONFIRMADA");
        assertThat(dto.getCreadaEn().toLocalDateTime()).isEqualTo(LocalDateTime.of(2026, 7, 5, 10, 0));
    }
}
