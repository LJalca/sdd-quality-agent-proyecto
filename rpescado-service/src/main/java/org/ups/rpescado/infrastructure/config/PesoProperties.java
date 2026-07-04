package org.ups.rpescado.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "rpescado.peso")
public record PesoProperties(
        BigDecimal minKg,
        BigDecimal maxKg,
        BigDecimal atipicoMinKg,
        BigDecimal atipicoMaxKg
) {
}
