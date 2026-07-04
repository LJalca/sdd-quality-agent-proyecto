package org.ups.rpescado.application.usecase;

import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.model.EstadoDescarga;
import org.ups.rpescado.domain.model.TurnoOperativo;
import org.ups.rpescado.domain.port.DescargaRepository;
import org.ups.rpescado.domain.service.TurnoResolver;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public class IniciarDescargaUseCase {

    private final DescargaRepository descargaRepository;
    private final TurnoResolver turnoResolver;
    private final Clock clock;

    public IniciarDescargaUseCase(
            DescargaRepository descargaRepository,
            TurnoResolver turnoResolver,
            Clock clock) {
        this.descargaRepository = descargaRepository;
        this.turnoResolver = turnoResolver;
        this.clock = clock;
    }

    public DescargaCamion execute(String identificadorCamion, String operadorId) {
        Instant now = clock.instant();
        TurnoOperativo turno = turnoResolver.resolve(clock.instant().atZone(clock.getZone()).toLocalTime());
        DescargaCamion descarga = new DescargaCamion(
                UUID.randomUUID(),
                identificadorCamion,
                now,
                turno,
                EstadoDescarga.ACTIVA,
                operadorId
        );
        return descargaRepository.save(descarga);
    }
}
