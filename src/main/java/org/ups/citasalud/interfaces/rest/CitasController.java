package org.ups.citasalud.interfaces.rest;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.ups.citasalud.application.reservacita.ReservarCitaUseCase;
import org.ups.citasalud.domain.model.Cita;
import org.ups.citasalud.domain.port.CitaRepository;
import org.ups.citasalud.interfaces.rest.generated.api.CitasApi;
import org.ups.citasalud.interfaces.rest.generated.api.DisponibilidadApi;
import org.ups.citasalud.interfaces.rest.generated.model.SolicitudReservaCita;

/**
 * Implementa las interfaces generadas por openapi-generator a partir del contrato
 * (Principio IV, API-First), delegando la logica de negocio en {@link ReservarCitaUseCase}.
 */
@RestController
public class CitasController implements DisponibilidadApi, CitasApi {

    private final CitaRepository citaRepository;
    private final ReservarCitaUseCase reservarCitaUseCase;

    public CitasController(CitaRepository citaRepository, ReservarCitaUseCase reservarCitaUseCase) {
        this.citaRepository = citaRepository;
        this.reservarCitaUseCase = reservarCitaUseCase;
    }

    @Override
    public ResponseEntity<List<org.ups.citasalud.interfaces.rest.generated.model.FranjaHoraria>>
            listarFranjasDisponibles(UUID medicoId, LocalDate fecha) {
        List<org.ups.citasalud.interfaces.rest.generated.model.FranjaHoraria> franjas = citaRepository
                .buscarFranjasDisponibles(medicoId, fecha)
                .stream()
                .map(CitaDtoMapper::toDto)
                .toList();
        return ResponseEntity.ok(franjas);
    }

    @Override
    public ResponseEntity<org.ups.citasalud.interfaces.rest.generated.model.Cita> reservarCita(
            SolicitudReservaCita solicitudReservaCita) {
        Cita cita = reservarCitaUseCase.reservar(
                solicitudReservaCita.getPacienteId(), solicitudReservaCita.getFranjaHorariaId());
        return ResponseEntity.status(HttpStatus.CREATED).body(CitaDtoMapper.toDto(cita));
    }
}
