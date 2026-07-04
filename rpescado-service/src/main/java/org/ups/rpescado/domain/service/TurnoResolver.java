package org.ups.rpescado.domain.service;

import org.ups.rpescado.domain.model.TurnoOperativo;
import org.ups.rpescado.domain.model.TurnoWindows;

import java.time.LocalTime;

public class TurnoResolver {

    private final TurnoWindows windows;

    public TurnoResolver(TurnoWindows windows) {
        this.windows = windows;
    }

    public TurnoOperativo resolve(LocalTime time) {
        if (!time.isBefore(windows.tardeInicio()) && time.isBefore(windows.nocheInicio())) {
            return TurnoOperativo.TARDE;
        }
        if (!time.isBefore(windows.nocheInicio()) || time.isBefore(windows.mananaInicio())) {
            return TurnoOperativo.NOCHE;
        }
        return TurnoOperativo.MANANA;
    }
}
