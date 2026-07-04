package org.ups.rpescado.unit.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.rpescado.application.usecase.RegistrarPesoCajaUseCase;
import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.ups.rpescado.domain.model.EstadoDescarga;
import org.ups.rpescado.domain.model.PesoLimits;
import org.ups.rpescado.domain.model.RegistroPesoCaja;
import org.ups.rpescado.domain.model.TurnoOperativo;
import org.ups.rpescado.domain.port.DescargaRepository;
import org.ups.rpescado.domain.port.RegistroPesoRepository;
import org.ups.rpescado.domain.service.PesoValidator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarPesoCajaUseCaseTest {

    private static final UUID DESCARGA_ID = UUID.randomUUID();
    private static final Instant FIXED = Instant.parse("2026-06-27T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(FIXED, ZoneId.of("UTC"));

    @Mock
    private DescargaRepository descargaRepository;
    @Mock
    private RegistroPesoRepository registroPesoRepository;

    private RegistrarPesoCajaUseCase useCase;
    private DescargaCamion descargaActiva;

    @BeforeEach
    void setUp() {
        PesoValidator pesoValidator = new PesoValidator(new PesoLimits(
                new BigDecimal("0.5"),
                new BigDecimal("200"),
                new BigDecimal("1.0"),
                new BigDecimal("150.0")
        ));
        useCase = new RegistrarPesoCajaUseCase(
                descargaRepository, registroPesoRepository, pesoValidator, CLOCK);
        descargaActiva = new DescargaCamion(
                DESCARGA_ID, "CAM-1", FIXED, TurnoOperativo.MANANA, EstadoDescarga.ACTIVA, "op.01");
    }

    @Test
    void registraPesoExitosamente() {
        when(descargaRepository.findById(DESCARGA_ID)).thenReturn(Optional.of(descargaActiva));
        when(registroPesoRepository.existsByDescargaIdAndNumeroCaja(DESCARGA_ID, 2)).thenReturn(false);
        when(registroPesoRepository.save(any(RegistroPesoCaja.class))).thenAnswer(inv -> inv.getArgument(0));

        RegistroPesoCaja result = useCase.execute(DESCARGA_ID, 2, new BigDecimal("25.5"), "op.01", false);

        assertEquals(2, result.numeroCaja());
        assertEquals(new BigDecimal("25.5"), result.pesoKg());
        assertEquals(TurnoOperativo.MANANA, result.turno());
    }

    @Test
    void fallaSiDescargaNoExiste() {
        when(descargaRepository.findById(DESCARGA_ID)).thenReturn(Optional.empty());

        DomainException ex = assertThrows(DomainException.class,
                () -> useCase.execute(DESCARGA_ID, 1, new BigDecimal("10"), "op.01", false));
        assertEquals(ErrorCode.DESCARGA_NO_ENCONTRADA, ex.getCode());
    }

    @Test
    void fallaSiDescargaNoActiva() {
        DescargaCamion finalizada = descargaActiva.withEstado(EstadoDescarga.FINALIZADA);
        when(descargaRepository.findById(DESCARGA_ID)).thenReturn(Optional.of(finalizada));

        DomainException ex = assertThrows(DomainException.class,
                () -> useCase.execute(DESCARGA_ID, 1, new BigDecimal("10"), "op.01", false));
        assertEquals(ErrorCode.DESCARGA_NO_ACTIVA, ex.getCode());
    }

    @Test
    void fallaSiPesoInvalido() {
        when(descargaRepository.findById(DESCARGA_ID)).thenReturn(Optional.of(descargaActiva));

        DomainException ex = assertThrows(DomainException.class,
                () -> useCase.execute(DESCARGA_ID, 1, BigDecimal.ZERO, "op.01", false));
        assertEquals(ErrorCode.PESO_INVALIDO, ex.getCode());
        verify(registroPesoRepository, never()).save(any());
    }

    @Test
    void fallaSiCajaDuplicada() {
        when(descargaRepository.findById(DESCARGA_ID)).thenReturn(Optional.of(descargaActiva));
        when(registroPesoRepository.existsByDescargaIdAndNumeroCaja(DESCARGA_ID, 1)).thenReturn(true);

        DomainException ex = assertThrows(DomainException.class,
                () -> useCase.execute(DESCARGA_ID, 1, new BigDecimal("10"), "op.01", false));
        assertEquals(ErrorCode.CAJA_DUPLICADA, ex.getCode());
    }

    @Test
    void fallaSiAtipicoSinConfirmacion() {
        when(descargaRepository.findById(DESCARGA_ID)).thenReturn(Optional.of(descargaActiva));

        DomainException ex = assertThrows(DomainException.class,
                () -> useCase.execute(DESCARGA_ID, 3, new BigDecimal("0.8"), "op.01", false));
        assertEquals(ErrorCode.PESO_ATIPICO_SIN_CONFIRMACION, ex.getCode());
    }

    @Test
    void aceptaAtipicoConConfirmacion() {
        when(descargaRepository.findById(DESCARGA_ID)).thenReturn(Optional.of(descargaActiva));
        when(registroPesoRepository.existsByDescargaIdAndNumeroCaja(DESCARGA_ID, 3)).thenReturn(false);
        when(registroPesoRepository.save(any(RegistroPesoCaja.class))).thenAnswer(inv -> inv.getArgument(0));

        RegistroPesoCaja result = useCase.execute(DESCARGA_ID, 3, new BigDecimal("0.8"), "op.01", true);

        assertEquals(new BigDecimal("0.8"), result.pesoKg());
    }
}
