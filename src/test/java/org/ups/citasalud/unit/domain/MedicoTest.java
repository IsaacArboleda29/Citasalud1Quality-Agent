package org.ups.citasalud.unit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.Medico;

class MedicoTest {

    @Test
    void dadosDatosValidos_cuandoSeCreaElMedico_entoncesExponeSusCampos() {
        UUID id = UUID.randomUUID();

        Medico medico = new Medico(id, "Medicina General");

        assertThat(medico.id()).isEqualTo(id);
        assertThat(medico.especialidad()).isEqualTo("Medicina General");
    }

    @Test
    void dadoUnIdNulo_cuandoSeCreaElMedico_entoncesLanzaExcepcion() {
        assertThatThrownBy(() -> new Medico(null, "Medicina General"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dadaUnaEspecialidadVacia_cuandoSeCreaElMedico_entoncesLanzaExcepcion() {
        assertThatThrownBy(() -> new Medico(UUID.randomUUID(), " "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
