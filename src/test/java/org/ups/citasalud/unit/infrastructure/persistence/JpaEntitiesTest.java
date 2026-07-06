package org.ups.citasalud.unit.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.infrastructure.persistence.CitaJpaEntity;
import org.ups.citasalud.infrastructure.persistence.FranjaHorariaJpaEntity;
import org.ups.citasalud.infrastructure.persistence.PacienteJpaEntity;

/** Pruebas de los getters/constructores de las entidades JPA (mapeo persistente, Principio I). */
class JpaEntitiesTest {

    @Test
    void dadaUnaFranjaHorariaJpaEntity_cuandoSeConsultanSusGetters_entoncesDevuelveLosValoresAsignados() {
        UUID id = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        FranjaHorariaJpaEntity entity = new FranjaHorariaJpaEntity(id, medicoId, LocalDate.of(2026, 7, 10),
                LocalTime.of(8, 0), LocalTime.of(8, 30), "DISPONIBLE");

        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getMedicoId()).isEqualTo(medicoId);
        assertThat(entity.getFecha()).isEqualTo(LocalDate.of(2026, 7, 10));
        assertThat(entity.getHoraInicio()).isEqualTo(LocalTime.of(8, 0));
        assertThat(entity.getHoraFin()).isEqualTo(LocalTime.of(8, 30));
        assertThat(entity.getEstado()).isEqualTo("DISPONIBLE");
    }

    @Test
    void dadaUnaCitaJpaEntity_cuandoSeConsultanSusGetters_entoncesDevuelveLosValoresAsignados() {
        UUID id = UUID.randomUUID();
        UUID pacienteId = UUID.randomUUID();
        UUID franjaHorariaId = UUID.randomUUID();
        LocalDateTime creadaEn = LocalDateTime.of(2026, 7, 5, 10, 0);
        CitaJpaEntity entity = new CitaJpaEntity(id, pacienteId, franjaHorariaId, "CONFIRMADA", creadaEn);

        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getPacienteId()).isEqualTo(pacienteId);
        assertThat(entity.getFranjaHorariaId()).isEqualTo(franjaHorariaId);
        assertThat(entity.getEstado()).isEqualTo("CONFIRMADA");
        assertThat(entity.getCreadaEn()).isEqualTo(creadaEn);
    }

    @Test
    void dadaUnaPacienteJpaEntity_cuandoSeConsultanSusGetters_entoncesDevuelveLosValoresAsignados() {
        UUID id = UUID.randomUUID();
        PacienteJpaEntity entity = new PacienteJpaEntity(id, "+573001112233");

        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getNumeroWhatsapp()).isEqualTo("+573001112233");
    }

    @Test
    void dadaLaConstruccionSinArgumentosRequeridaPorJpa_cuandoSeInvoca_entoncesNoLanzaExcepcion()
            throws ReflectiveOperationException {
        var constructor = PacienteJpaEntity.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        Object entity = constructor.newInstance();

        assertThat(entity).isNotNull();
    }
}
