package org.ups.rpescado.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.rpescado.infrastructure.persistence.entity.RegistroPesoCajaEntity;

import java.util.List;
import java.util.UUID;

public interface RegistroPesoJpaRepository extends JpaRepository<RegistroPesoCajaEntity, UUID> {

    List<RegistroPesoCajaEntity> findByDescargaIdOrderByNumeroCajaAsc(UUID descargaId);

    boolean existsByDescargaIdAndNumeroCaja(UUID descargaId, int numeroCaja);
}
