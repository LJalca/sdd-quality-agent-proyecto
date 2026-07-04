package org.ups.rpescado.domain.port;

import org.ups.rpescado.domain.model.RegistroPesoCaja;

import java.util.List;
import java.util.UUID;

public interface RegistroPesoRepository {

    RegistroPesoCaja save(RegistroPesoCaja registro);

    List<RegistroPesoCaja> findByDescargaId(UUID descargaId);

    boolean existsByDescargaIdAndNumeroCaja(UUID descargaId, int numeroCaja);
}
