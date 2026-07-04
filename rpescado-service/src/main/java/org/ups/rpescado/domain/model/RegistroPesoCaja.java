package org.ups.rpescado.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RegistroPesoCaja(
        UUID id,
        UUID descargaId,
        int numeroCaja,
        BigDecimal pesoKg,
        Instant fechaRegistro,
        TurnoOperativo turno,
        String operadorId
) {
}
