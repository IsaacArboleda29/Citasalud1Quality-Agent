package org.ups.citasalud.unit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.EstadoFranja;
import org.ups.citasalud.domain.model.FranjaHoraria;
import org.ups.citasalud.domain.model.FranjaNoDisponibleException;

class FranjaHorariaTest {

    private FranjaHoraria franjaDisponible(LocalDate fecha, LocalTime horaInicio) {
        return new FranjaHoraria(UUID.randomUUID(), UUID.randomUUID(), fecha, horaInicio,
                horaInicio.plusMinutes(30), EstadoFranja.DISPONIBLE);
    }

    @Test
    void dadaUnaFranjaDisponible_cuandoSeOcupa_entoncesQuedaOcupada() {
        FranjaHoraria franja = franjaDisponible(LocalDate.now().plusDays(1), LocalTime.of(9, 0));

        franja.ocupar();

        assertThat(franja.estado()).isEqualTo(EstadoFranja.OCUPADA);
        assertThat(franja.estaDisponible()).isFalse();
    }

    @Test
    void dadaUnaFranjaYaOcupada_cuandoSeIntentaOcuparDeNuevo_entoncesLanzaFranjaNoDisponible() {
        FranjaHoraria franja = franjaDisponible(LocalDate.now().plusDays(1), LocalTime.of(9, 0));
        franja.ocupar();

        assertThatThrownBy(franja::ocupar).isInstanceOf(FranjaNoDisponibleException.class);
    }

    @Test
    void dadaUnaFranjaConInicioFuturo_cuandoSeConsultaVigencia_entoncesEsVigente() {
        FranjaHoraria franja = franjaDisponible(LocalDate.now().plusDays(1), LocalTime.of(9, 0));

        boolean vigente = franja.estaVigente(LocalDateTime.now());

        assertThat(vigente).isTrue();
    }

    @Test
    void dadaUnaFranjaConInicioPasado_cuandoSeConsultaVigencia_entoncesNoEsVigente() {
        FranjaHoraria franja = franjaDisponible(LocalDate.now().minusDays(1), LocalTime.of(9, 0));

        boolean vigente = franja.estaVigente(LocalDateTime.now());

        assertThat(vigente).isFalse();
    }
}
