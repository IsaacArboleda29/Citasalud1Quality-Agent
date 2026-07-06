package org.ups.citasalud.functional;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.ups.citasalud.domain.port.NotificacionPaciente;

import java.util.UUID;

/** Step definitions para src/test/resources/features/reserva-cita-online.feature (US-01). */
public class ReservaCitaStepDefinitions {

    private static final UUID PACIENTE_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID OTRO_PACIENTE_ID = UUID.fromString("44444444-4444-4444-4444-444444444444");
    private static final String MEDICO_ID = "11111111-1111-1111-1111-111111111111";
    private static final String FECHA = "2026-07-10";
    private static final String FRANJA_ESCENARIO_1 = "55555555-5555-5555-5555-555555555551";
    private static final String FRANJA_ESCENARIO_2 = "55555555-5555-5555-5555-555555555552";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NotificacionPaciente notificacionPaciente;

    private ResultActions resultado;

    @Given("que el paciente accede al sistema fuera del horario de atención telefónica")
    public void accedeFueraDeHorario() {
        // La disponibilidad 24/7 es una propiedad del sistema (FR-001); no requiere setup adicional.
    }

    @When("elige un médico, una fecha y una franja horaria disponibles y confirma la reserva")
    public void reservaFranjaDisponible() throws Exception {
        mockMvc.perform(get("/medicos/{medicoId}/franjas", MEDICO_ID).param("fecha", FECHA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='" + FRANJA_ESCENARIO_1 + "')].estado").value("DISPONIBLE"));

        resultado = mockMvc.perform(post("/citas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoReserva(PACIENTE_ID.toString(), FRANJA_ESCENARIO_1)));
    }

    @Then("la cita queda registrada")
    public void citaQuedaRegistrada() throws Exception {
        resultado.andExpect(status().isCreated());
    }

    @Then("el paciente recibe una confirmación por WhatsApp")
    public void recibeConfirmacionPorWhatsapp() {
        verify(notificacionPaciente).notificarConfirmacion(argThat(cita -> cita.pacienteId().equals(PACIENTE_ID)));
    }

    @Given("que un paciente ya reservó una franja horaria disponible")
    public void unPacienteYaReservoLaFranja() throws Exception {
        mockMvc.perform(post("/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoReserva(PACIENTE_ID.toString(), FRANJA_ESCENARIO_2)))
                .andExpect(status().isCreated());
    }

    @When("otro paciente intenta confirmar la misma franja horaria")
    public void otroPacienteIntentaConfirmarLaMismaFranja() throws Exception {
        resultado = mockMvc.perform(post("/citas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpoReserva(OTRO_PACIENTE_ID.toString(), FRANJA_ESCENARIO_2)));
    }

    @Then("el sistema la muestra como no disponible")
    public void elSistemaLaMuestraComoNoDisponible() throws Exception {
        resultado.andExpect(status().isConflict());
    }

    @Then("el paciente es invitado a elegir otra franja")
    public void elPacienteEsInvitadoAElegirOtraFranja() throws Exception {
        resultado.andExpect(jsonPath("$.mensaje").exists());
    }

    private static String cuerpoReserva(String pacienteId, String franjaHorariaId) {
        return """
                {"pacienteId":"%s","franjaHorariaId":"%s"}
                """.formatted(pacienteId, franjaHorariaId);
    }
}
