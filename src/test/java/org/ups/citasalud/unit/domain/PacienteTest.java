package org.ups.citasalud.unit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.Paciente;

class PacienteTest {

    @Test
    void dadosDatosValidos_cuandoSeCreaElPaciente_entoncesExponeSusCampos() {
        UUID id = UUID.randomUUID();

        Paciente paciente = new Paciente(id, "+573001112233");

        assertThat(paciente.id()).isEqualTo(id);
        assertThat(paciente.numeroWhatsapp()).isEqualTo("+573001112233");
    }

    @Test
    void dadoUnIdNulo_cuandoSeCreaElPaciente_entoncesLanzaExcepcion() {
        assertThatThrownBy(() -> new Paciente(null, "+573001112233"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dadoUnNumeroWhatsappVacio_cuandoSeCreaElPaciente_entoncesLanzaExcepcion() {
        assertThatThrownBy(() -> new Paciente(UUID.randomUUID(), " "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
