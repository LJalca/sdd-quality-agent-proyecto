package org.ups.rpescado.application.usecase;

import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.model.EstadoDescarga;
import org.ups.rpescado.domain.port.DescargaRepository;

import java.util.UUID;

public class FinalizarDescargaUseCase {

    private final DescargaRepository descargaRepository;

    public FinalizarDescargaUseCase(DescargaRepository descargaRepository) {
        this.descargaRepository = descargaRepository;
    }

    public DescargaCamion execute(UUID descargaId) {
        DescargaCamion descarga = descargaRepository.findById(descargaId)
                .orElseThrow(() -> new DomainException(ErrorCode.DESCARGA_NO_ENCONTRADA));
        if (descarga.estado() == EstadoDescarga.FINALIZADA) {
            throw new DomainException(ErrorCode.DESCARGA_YA_FINALIZADA);
        }
        return descargaRepository.save(descarga.withEstado(EstadoDescarga.FINALIZADA));
    }
}
