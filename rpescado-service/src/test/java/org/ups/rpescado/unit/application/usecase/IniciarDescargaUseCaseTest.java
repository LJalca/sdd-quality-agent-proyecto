package org.ups.rpescado.unit.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.rpescado.application.usecase.IniciarDescargaUseCase;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.model.EstadoDescarga;
import org.ups.rpescado.domain.model.TurnoOperativo;
import org.ups.rpescado.domain.port.DescargaRepository;
import org.ups.rpescado.domain.service.TurnoResolver;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IniciarDescargaUseCaseTest {

    private static final Instant FIXED = Instant.parse("2026-06-27T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(FIXED, ZoneId.of("UTC"));

    @Mock
    private DescargaRepository descargaRepository;

    private IniciarDescargaUseCase useCase;

    @BeforeEach
    void setUp() {
        TurnoResolver turnoResolver = new TurnoResolver(
                new org.ups.rpescado.domain.model.TurnoWindows(
                        LocalTime.of(6, 0),
                        LocalTime.of(14, 0),
                        LocalTime.of(22, 0)
                )
        );
        useCase = new IniciarDescargaUseCase(descargaRepository, turnoResolver, CLOCK);
    }

    @Test
    void creaDescargaActivaConTurnoResuelto() {
        when(descargaRepository.save(any(DescargaCamion.class))).thenAnswer(inv -> inv.getArgument(0));

        DescargaCamion result = useCase.execute("CAM-001", "op.01");

        assertEquals(EstadoDescarga.ACTIVA, result.estado());
        assertEquals("CAM-001", result.identificadorCamion());
        assertEquals("op.01", result.operadorInicio());
        assertEquals(TurnoOperativo.MANANA, result.turno());
        assertEquals(FIXED, result.fechaInicio());
    }
}
