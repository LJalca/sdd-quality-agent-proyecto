package org.ups.rpescado.unit.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;
import org.ups.rpescado.domain.model.PesoLimits;
import org.ups.rpescado.domain.service.PesoValidator;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PesoValidatorTest {

    private PesoValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PesoValidator(new PesoLimits(
                new BigDecimal("0.5"),
                new BigDecimal("200"),
                new BigDecimal("1.0"),
                new BigDecimal("150.0")
        ));
    }

    @Test
    void aceptaPesoValido() {
        assertDoesNotThrow(() -> validator.validate(new BigDecimal("25.5"), false));
    }

    @Test
    void rechazaPesoCero() {
        DomainException ex = assertThrows(DomainException.class,
                () -> validator.validate(BigDecimal.ZERO, false));
        assertEquals(ErrorCode.PESO_INVALIDO, ex.getCode());
    }

    @Test
    void rechazaPesoFueraDeRango() {
        DomainException ex = assertThrows(DomainException.class,
                () -> validator.validate(new BigDecimal("250"), false));
        assertEquals(ErrorCode.PESO_FUERA_DE_RANGO, ex.getCode());
    }

    @Test
    void rechazaAtipicoSinConfirmacion() {
        DomainException ex = assertThrows(DomainException.class,
                () -> validator.validate(new BigDecimal("0.8"), false));
        assertEquals(ErrorCode.PESO_ATIPICO_SIN_CONFIRMACION, ex.getCode());
    }

    @Test
    void aceptaAtipicoConConfirmacion() {
        assertDoesNotThrow(() -> validator.validate(new BigDecimal("0.8"), true));
    }
}
