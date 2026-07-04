package org.ups.rpescado.integration.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.model.EstadoDescarga;
import org.ups.rpescado.domain.model.TurnoOperativo;
import org.ups.rpescado.infrastructure.persistence.adapter.DescargaRepositoryAdapter;
import org.ups.rpescado.infrastructure.persistence.repository.DescargaJpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DescargaRepositoryAdapterIT {

    @Autowired
    private DescargaRepositoryAdapter adapter;

    @Autowired
    private DescargaJpaRepository jpaRepository;

    @Test
    void persisteYRecuperaDescarga() {
        UUID id = UUID.randomUUID();
        DescargaCamion descarga = new DescargaCamion(
                id, "CAM-IT-001", Instant.parse("2026-06-27T08:00:00Z"),
                TurnoOperativo.MANANA, EstadoDescarga.ACTIVA, "op.it");

        DescargaCamion saved = adapter.save(descarga);
        Optional<DescargaCamion> found = adapter.findById(id);

        assertEquals(saved.id(), found.orElseThrow().id());
        assertEquals("CAM-IT-001", found.get().identificadorCamion());
        assertEquals(EstadoDescarga.ACTIVA, found.get().estado());
    }

    @Test
    void actualizaEstadoDescarga() {
        UUID id = UUID.randomUUID();
        adapter.save(new DescargaCamion(
                id, "CAM-IT-002", Instant.parse("2026-06-27T08:00:00Z"),
                TurnoOperativo.TARDE, EstadoDescarga.ACTIVA, "op.it"));

        DescargaCamion finalizada = adapter.findById(id).orElseThrow()
                .withEstado(EstadoDescarga.FINALIZADA);
        adapter.save(finalizada);
        jpaRepository.flush();

        assertEquals(EstadoDescarga.FINALIZADA, adapter.findById(id).orElseThrow().estado());
    }

    @Test
    void retornaVacioSiNoExiste() {
        assertTrue(adapter.findById(UUID.randomUUID()).isEmpty());
    }
}
