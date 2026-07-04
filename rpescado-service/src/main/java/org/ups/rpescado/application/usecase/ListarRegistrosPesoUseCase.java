package org.ups.rpescado.application.usecase;

import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;
import org.ups.rpescado.domain.model.RegistroPesoCaja;
import org.ups.rpescado.domain.port.DescargaRepository;
import org.ups.rpescado.domain.port.RegistroPesoRepository;

import java.util.List;
import java.util.UUID;

public class ListarRegistrosPesoUseCase {

    private final DescargaRepository descargaRepository;
    private final RegistroPesoRepository registroPesoRepository;

    public ListarRegistrosPesoUseCase(
            DescargaRepository descargaRepository,
            RegistroPesoRepository registroPesoRepository) {
        this.descargaRepository = descargaRepository;
        this.registroPesoRepository = registroPesoRepository;
    }

    public List<RegistroPesoCaja> execute(UUID descargaId) {
        descargaRepository.findById(descargaId)
                .orElseThrow(() -> new DomainException(ErrorCode.DESCARGA_NO_ENCONTRADA));
        return registroPesoRepository.findByDescargaId(descargaId);
    }
}
