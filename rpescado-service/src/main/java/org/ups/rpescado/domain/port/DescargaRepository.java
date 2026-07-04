package org.ups.rpescado.domain.port;

import org.ups.rpescado.domain.model.DescargaCamion;

import java.util.Optional;
import java.util.UUID;

public interface DescargaRepository {

    DescargaCamion save(DescargaCamion descarga);

    Optional<DescargaCamion> findById(UUID id);
}
