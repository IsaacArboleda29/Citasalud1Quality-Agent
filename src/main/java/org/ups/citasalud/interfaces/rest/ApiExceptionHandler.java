package org.ups.citasalud.interfaces.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.ups.citasalud.domain.model.FranjaInvalidaException;
import org.ups.citasalud.domain.model.FranjaNoDisponibleException;

/** Traduce las excepciones de dominio a las respuestas de error del contrato (FR-007). */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(FranjaNoDisponibleException.class)
    public ResponseEntity<org.ups.citasalud.interfaces.rest.generated.model.Error> manejarFranjaNoDisponible(
            FranjaNoDisponibleException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new org.ups.citasalud.interfaces.rest.generated.model.Error()
                        .codigo("FRANJA_NO_DISPONIBLE")
                        .mensaje(ex.getMessage()));
    }

    @ExceptionHandler(FranjaInvalidaException.class)
    public ResponseEntity<org.ups.citasalud.interfaces.rest.generated.model.Error> manejarFranjaInvalida(
            FranjaInvalidaException ex) {
        return ResponseEntity.status(HttpStatus.valueOf(422)).body(
                new org.ups.citasalud.interfaces.rest.generated.model.Error()
                        .codigo("FRANJA_INVALIDA")
                        .mensaje(ex.getMessage()));
    }
}
