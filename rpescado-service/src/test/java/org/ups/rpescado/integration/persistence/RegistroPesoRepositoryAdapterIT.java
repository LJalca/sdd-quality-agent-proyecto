package org.ups.rpescado.integration.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.model.EstadoDescarga;
import org.ups.rpescado.domain.model.RegistroPesoCaja;
import org.ups.rpescado.domain.model.TurnoOperativo;
import org.ups.rpescado.infrastructure.persistence.adapter.DescargaRepositoryAdapter;
import org.ups.rpescado.infrastructure.persistence.adapter.RegistroPesoRepositoryAdapter;
import org.ups.rpescado.infrastructure.persistence.repository.RegistroPesoJpaRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RegistroPesoRepositoryAdapterIT {

    @Autowired
    private RegistroPesoRepositoryAdapter registroAdapter;

    @Autowired
    private DescargaRepositoryAdapter descargaAdapter;

    @Autowired
    private RegistroPesoJpaRepository jpaRepository;

    private UUID descargaId;

    @BeforeEach
    void setUp() {
        descargaId = UUID.randomUUID();
        descargaAdapter.save(new DescargaCamion(
                descargaId, "CAM-IT-003", Instant.parse("2026-06-27T08:00:00Z"),
                TurnoOperativo.MANANA, EstadoDescarga.ACTIVA, "op.it"));
    }

    @Test
    void persisteYListaRegistrosOrdenados() {
        registroAdapter.save(registro(2, "18.50"));
        registroAdapter.save(registro(1, "20.00"));

        List<RegistroPesoCaja> registros = registroAdapter.findByDescargaId(descargaId);

        assertEquals(2, registros.size());
        assertEquals(1, registros.get(0).numeroCaja());
        assertEquals(2, registros.get(1).numeroCaja());
    }

    @Test
    void detectaCajaDuplicada() {
        registroAdapter.save(registro(5, "15.00"));

        assertTrue(registroAdapter.existsByDescargaIdAndNumeroCaja(descargaId, 5));
        assertFalse(registroAdapter.existsByDescargaIdAndNumeroCaja(descargaId, 6));
        assertEquals(1, registroAdapter.findByDescargaId(descargaId).size());
    }

    private RegistroPesoCaja registro(int numeroCaja, String peso) {
        return new RegistroPesoCaja(
                UUID.randomUUID(),
                descargaId,
                numeroCaja,
                new BigDecimal(peso),
                Instant.parse("2026-06-27T09:00:00Z"),
                TurnoOperativo.MANANA,
                "op.it"
        );
    }
}
