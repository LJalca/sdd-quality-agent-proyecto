package org.ups.rpescado.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.rpescado.infrastructure.persistence.entity.DescargaCamionEntity;

import java.util.UUID;

public interface DescargaJpaRepository extends JpaRepository<DescargaCamionEntity, UUID> {
}
