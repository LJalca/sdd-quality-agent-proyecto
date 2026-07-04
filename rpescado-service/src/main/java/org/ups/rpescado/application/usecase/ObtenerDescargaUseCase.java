package org.ups.rpescado.application.usecase;

import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.port.DescargaRepository;

import java.util.UUID;

public class ObtenerDescargaUseCase {

    private final DescargaRepository descargaRepository;

    public ObtenerDescargaUseCase(DescargaRepository descargaRepository) {
        this.descargaRepository = descargaRepository;
    }

    public DescargaCamion execute(UUID descargaId) {
        return descargaRepository.findById(descargaId)
                .orElseThrow(() -> new DomainException(ErrorCode.DESCARGA_NO_ENCONTRADA));
    }
}
