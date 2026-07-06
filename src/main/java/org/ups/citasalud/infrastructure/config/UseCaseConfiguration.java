package org.ups.citasalud.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.ups.citasalud.application.reservacita.ReservarCitaUseCase;
import org.ups.citasalud.domain.port.CitaRepository;
import org.ups.citasalud.domain.port.NotificacionPaciente;

/**
 * Cablea los casos de uso como beans de Spring sin que la capa {@code application}
 * dependa del framework (Principio I, Clean Architecture: el dominio y los casos de uso
 * permanecen independientes de Spring).
 */
@Configuration
public class UseCaseConfiguration {

    @Bean
    public ReservarCitaUseCase reservarCitaUseCase(CitaRepository citaRepository,
                                                     NotificacionPaciente notificacionPaciente) {
        return new ReservarCitaUseCase(citaRepository, notificacionPaciente);
    }
}
