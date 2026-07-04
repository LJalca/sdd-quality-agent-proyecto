package org.ups.rpescado.domain.model;

import java.time.LocalTime;

public record TurnoWindows(LocalTime mananaInicio, LocalTime tardeInicio, LocalTime nocheInicio) {
}
