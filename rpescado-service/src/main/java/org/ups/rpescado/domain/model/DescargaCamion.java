package org.ups.rpescado.domain.model;

import java.time.Instant;
import java.util.UUID;

public record DescargaCamion(
        UUID id,
        String identificadorCamion,
        Instant fechaInicio,
        TurnoOperativo turno,
        EstadoDescarga estado,
        String operadorInicio
) {

    public DescargaCamion withEstado(EstadoDescarga nuevoEstado) {
        return new DescargaCamion(id, identificadorCamion, fechaInicio, turno, nuevoEstado, operadorInicio);
    }
}
