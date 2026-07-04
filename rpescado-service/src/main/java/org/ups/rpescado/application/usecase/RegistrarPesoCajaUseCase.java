package org.ups.rpescado.application.usecase;

import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.model.EstadoDescarga;
import org.ups.rpescado.domain.model.RegistroPesoCaja;
import org.ups.rpescado.domain.port.DescargaRepository;
import org.ups.rpescado.domain.port.RegistroPesoRepository;
import org.ups.rpescado.domain.service.PesoValidator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public class RegistrarPesoCajaUseCase {

    private final DescargaRepository descargaRepository;
    private final RegistroPesoRepository registroPesoRepository;
    private final PesoValidator pesoValidator;
    private final Clock clock;

    public RegistrarPesoCajaUseCase(
            DescargaRepository descargaRepository,
            RegistroPesoRepository registroPesoRepository,
            PesoValidator pesoValidator,
            Clock clock) {
        this.descargaRepository = descargaRepository;
        this.registroPesoRepository = registroPesoRepository;
        this.pesoValidator = pesoValidator;
        this.clock = clock;
    }

    public RegistroPesoCaja execute(
            UUID descargaId,
            int numeroCaja,
            BigDecimal pesoKg,
            String operadorId,
            boolean confirmarAtipico) {
        DescargaCamion descarga = descargaRepository.findById(descargaId)
                .orElseThrow(() -> new DomainException(ErrorCode.DESCARGA_NO_ENCONTRADA));
        if (descarga.estado() != EstadoDescarga.ACTIVA) {
            throw new DomainException(ErrorCode.DESCARGA_NO_ACTIVA);
        }
        pesoValidator.validate(pesoKg, confirmarAtipico);
        if (registroPesoRepository.existsByDescargaIdAndNumeroCaja(descargaId, numeroCaja)) {
            throw new DomainException(ErrorCode.CAJA_DUPLICADA);
        }
        Instant now = clock.instant();
        RegistroPesoCaja registro = new RegistroPesoCaja(
                UUID.randomUUID(),
                descargaId,
                numeroCaja,
                pesoKg,
                now,
                descarga.turno(),
                operadorId
        );
        return registroPesoRepository.save(registro);
    }
}
