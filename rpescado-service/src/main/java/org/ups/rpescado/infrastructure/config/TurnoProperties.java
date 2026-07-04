package org.ups.rpescado.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rpescado.turno")
public record TurnoProperties(
        String mananaInicio,
        String tardeInicio,
        String nocheInicio
) {
}
