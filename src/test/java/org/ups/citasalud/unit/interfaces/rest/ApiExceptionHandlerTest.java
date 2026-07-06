package org.ups.citasalud.unit.interfaces.rest;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.ups.citasalud.domain.model.FranjaInvalidaException;
import org.ups.citasalud.domain.model.FranjaNoDisponibleException;
import org.ups.citasalud.interfaces.rest.ApiExceptionHandler;
import org.ups.citasalud.interfaces.rest.generated.model.Error;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void dadaUnaFranjaNoDisponibleException_cuandoSeManeja_entoncesRespondeConflicto() {
        UUID franjaId = UUID.randomUUID();

        ResponseEntity<Error> respuesta = handler.manejarFranjaNoDisponible(
                new FranjaNoDisponibleException(franjaId));

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(respuesta.getBody().getCodigo()).isEqualTo("FRANJA_NO_DISPONIBLE");
        assertThat(respuesta.getBody().getMensaje()).contains(franjaId.toString());
    }

    @Test
    void dadaUnaFranjaInvalidaException_cuandoSeManeja_entoncesRespondeNoProcesable() {
        UUID franjaId = UUID.randomUUID();

        ResponseEntity<Error> respuesta = handler.manejarFranjaInvalida(
                new FranjaInvalidaException(franjaId));

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.valueOf(422));
        assertThat(respuesta.getBody().getCodigo()).isEqualTo("FRANJA_INVALIDA");
        assertThat(respuesta.getBody().getMensaje()).contains(franjaId.toString());
    }
}
