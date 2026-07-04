package org.ups.rpescado.infrastructure.persistence.adapter;

import org.springframework.stereotype.Component;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.port.DescargaRepository;
import org.ups.rpescado.infrastructure.persistence.entity.DescargaCamionEntity;
import org.ups.rpescado.infrastructure.persistence.repository.DescargaJpaRepository;

import java.util.Optional;
import java.util.UUID;

@Component
public class DescargaRepositoryAdapter implements DescargaRepository {

    private final DescargaJpaRepository jpaRepository;

    public DescargaRepositoryAdapter(DescargaJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public DescargaCamion save(DescargaCamion descarga) {
        DescargaCamionEntity entity = jpaRepository.findById(descarga.id())
                .orElseGet(() -> new DescargaCamionEntity(descarga));
        entity.apply(descarga);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<DescargaCamion> findById(UUID id) {
        return jpaRepository.findById(id).map(DescargaCamionEntity::toDomain);
    }
}
