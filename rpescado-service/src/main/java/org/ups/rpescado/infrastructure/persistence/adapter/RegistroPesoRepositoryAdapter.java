package org.ups.rpescado.infrastructure.persistence.adapter;

import org.springframework.stereotype.Component;
import org.ups.rpescado.domain.model.RegistroPesoCaja;
import org.ups.rpescado.domain.port.RegistroPesoRepository;
import org.ups.rpescado.infrastructure.persistence.entity.RegistroPesoCajaEntity;
import org.ups.rpescado.infrastructure.persistence.repository.RegistroPesoJpaRepository;

import java.util.List;
import java.util.UUID;

@Component
public class RegistroPesoRepositoryAdapter implements RegistroPesoRepository {

    private final RegistroPesoJpaRepository jpaRepository;

    public RegistroPesoRepositoryAdapter(RegistroPesoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RegistroPesoCaja save(RegistroPesoCaja registro) {
        return jpaRepository.save(new RegistroPesoCajaEntity(registro)).toDomain();
    }

    @Override
    public List<RegistroPesoCaja> findByDescargaId(UUID descargaId) {
        return jpaRepository.findByDescargaIdOrderByNumeroCajaAsc(descargaId).stream()
                .map(RegistroPesoCajaEntity::toDomain)
                .toList();
    }

    @Override
    public boolean existsByDescargaIdAndNumeroCaja(UUID descargaId, int numeroCaja) {
        return jpaRepository.existsByDescargaIdAndNumeroCaja(descargaId, numeroCaja);
    }
}
