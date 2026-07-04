package org.ups.rpescado.unit.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ups.rpescado.domain.model.TurnoOperativo;
import org.ups.rpescado.domain.model.TurnoWindows;
import org.ups.rpescado.domain.service.TurnoResolver;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TurnoResolverTest {

    private TurnoResolver resolver;

    @BeforeEach
    void setUp() {
        resolver = new TurnoResolver(new TurnoWindows(
                LocalTime.of(6, 0),
                LocalTime.of(14, 0),
                LocalTime.of(22, 0)
        ));
    }

    @Test
    void resolveManana() {
        assertEquals(TurnoOperativo.MANANA, resolver.resolve(LocalTime.of(8, 0)));
        assertEquals(TurnoOperativo.MANANA, resolver.resolve(LocalTime.of(13, 59)));
    }

    @Test
    void resolveTarde() {
        assertEquals(TurnoOperativo.TARDE, resolver.resolve(LocalTime.of(14, 0)));
        assertEquals(TurnoOperativo.TARDE, resolver.resolve(LocalTime.of(21, 59)));
    }

    @Test
    void resolveNoche() {
        assertEquals(TurnoOperativo.NOCHE, resolver.resolve(LocalTime.of(22, 0)));
        assertEquals(TurnoOperativo.NOCHE, resolver.resolve(LocalTime.of(5, 59)));
    }
}
