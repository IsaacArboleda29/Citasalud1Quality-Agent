package org.ups.citasalud.integration.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.model.EstadoFranja;
import org.ups.citasalud.domain.model.FranjaHoraria;
import org.ups.citasalud.domain.model.FranjaNoDisponibleException;
import org.ups.citasalud.infrastructure.persistence.CitaRepositoryJpaAdapter;

@DataJpaTest
@Import(CitaRepositoryJpaAdapter.class)
class CitaRepositoryJpaAdapterIT {

    private static final UUID MEDICO_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PACIENTE_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID FRANJA_DISPONIBLE_ID = UUID.fromString("55555555-5555-5555-5555-555555555553");
    private static final LocalDate FECHA = LocalDate.of(2026, 7, 10);

    @Autowired
    private CitaRepositoryJpaAdapter adapter;

    @Test
    void dadoUnMedicoYFecha_cuandoSeBuscanFranjasDisponibles_entoncesDevuelveLasPrecargadasPorDataSql() {
        List<FranjaHoraria> franjas = adapter.buscarFranjasDisponibles(MEDICO_ID, FECHA);

        assertThat(franjas)
                .isNotEmpty()
                .allMatch(FranjaHoraria::estaDisponible)
                .allMatch(f -> f.medicoId().equals(MEDICO_ID));
    }

    @Test
    void dadaUnaFranjaDisponible_cuandoSeConfirmaReserva_entoncesTransicionaAOcupadaYCreaLaCita() {
        Cita cita = adapter.confirmarReserva(FRANJA_DISPONIBLE_ID, PACIENTE_ID, LocalDateTime.now());

        assertThat(cita.pacienteId()).isEqualTo(PACIENTE_ID);
        assertThat(cita.franjaHorariaId()).isEqualTo(FRANJA_DISPONIBLE_ID);

        FranjaHoraria franjaActualizada = adapter.buscarFranjaPorId(FRANJA_DISPONIBLE_ID).orElseThrow();
        assertThat(franjaActualizada.estado()).isEqualTo(EstadoFranja.OCUPADA);
    }

    @Test
    void dadaUnaFranjaYaReservada_cuandoSeIntentaConfirmarDeNuevo_entoncesLanzaFranjaNoDisponible() {
        adapter.confirmarReserva(FRANJA_DISPONIBLE_ID, PACIENTE_ID, LocalDateTime.now());

        assertThatThrownBy(() -> adapter.confirmarReserva(FRANJA_DISPONIBLE_ID, PACIENTE_ID, LocalDateTime.now()))
                .isInstanceOf(FranjaNoDisponibleException.class);
    }
}
