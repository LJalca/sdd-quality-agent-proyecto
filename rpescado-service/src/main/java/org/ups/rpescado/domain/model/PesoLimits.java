package org.ups.rpescado.domain.model;

import java.math.BigDecimal;

public record PesoLimits(
        BigDecimal minKg,
        BigDecimal maxKg,
        BigDecimal atipicoMinKg,
        BigDecimal atipicoMaxKg
) {
}
