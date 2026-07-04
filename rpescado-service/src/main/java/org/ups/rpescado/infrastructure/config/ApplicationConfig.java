package org.ups.rpescado.infrastructure.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.ups.rpescado.application.usecase.FinalizarDescargaUseCase;
import org.ups.rpescado.application.usecase.IniciarDescargaUseCase;
import org.ups.rpescado.application.usecase.ListarRegistrosPesoUseCase;
import org.ups.rpescado.application.usecase.ObtenerDescargaUseCase;
import org.ups.rpescado.application.usecase.RegistrarPesoCajaUseCase;
import org.ups.rpescado.domain.model.PesoLimits;
import org.ups.rpescado.domain.model.TurnoWindows;
import org.ups.rpescado.domain.port.DescargaRepository;
import org.ups.rpescado.domain.port.RegistroPesoRepository;
import org.ups.rpescado.domain.service.PesoValidator;
import org.ups.rpescado.domain.service.TurnoResolver;

import java.time.Clock;
import java.time.LocalTime;

@Configuration
@EnableConfigurationProperties({PesoProperties.class, TurnoProperties.class})
public class ApplicationConfig {

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    TurnoResolver turnoResolver(TurnoProperties turnoProperties) {
        TurnoWindows windows = new TurnoWindows(
                LocalTime.parse(turnoProperties.mananaInicio()),
                LocalTime.parse(turnoProperties.tardeInicio()),
                LocalTime.parse(turnoProperties.nocheInicio())
        );
        return new TurnoResolver(windows);
    }

    @Bean
    PesoValidator pesoValidator(PesoProperties pesoProperties) {
        PesoLimits limits = new PesoLimits(
                pesoProperties.minKg(),
                pesoProperties.maxKg(),
                pesoProperties.atipicoMinKg(),
                pesoProperties.atipicoMaxKg()
        );
        return new PesoValidator(limits);
    }

    @Bean
    IniciarDescargaUseCase iniciarDescargaUseCase(
            DescargaRepository descargaRepository,
            TurnoResolver turnoResolver,
            Clock clock) {
        return new IniciarDescargaUseCase(descargaRepository, turnoResolver, clock);
    }

    @Bean
    FinalizarDescargaUseCase finalizarDescargaUseCase(DescargaRepository descargaRepository) {
        return new FinalizarDescargaUseCase(descargaRepository);
    }

    @Bean
    RegistrarPesoCajaUseCase registrarPesoCajaUseCase(
            DescargaRepository descargaRepository,
            RegistroPesoRepository registroPesoRepository,
            PesoValidator pesoValidator,
            Clock clock) {
        return new RegistrarPesoCajaUseCase(descargaRepository, registroPesoRepository, pesoValidator, clock);
    }

    @Bean
    ListarRegistrosPesoUseCase listarRegistrosPesoUseCase(
            DescargaRepository descargaRepository,
            RegistroPesoRepository registroPesoRepository) {
        return new ListarRegistrosPesoUseCase(descargaRepository, registroPesoRepository);
    }

    @Bean
    ObtenerDescargaUseCase obtenerDescargaUseCase(DescargaRepository descargaRepository) {
        return new ObtenerDescargaUseCase(descargaRepository);
    }
}
