package org.ups.rpescado.domain.service;

import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;
import org.ups.rpescado.domain.model.PesoLimits;

import java.math.BigDecimal;

public class PesoValidator {

    private final PesoLimits limits;

    public PesoValidator(PesoLimits limits) {
        this.limits = limits;
    }

    public void validate(BigDecimal pesoKg, boolean confirmarAtipico) {
        if (pesoKg == null || pesoKg.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException(ErrorCode.PESO_INVALIDO);
        }
        if (pesoKg.compareTo(limits.minKg()) < 0 || pesoKg.compareTo(limits.maxKg()) > 0) {
            throw new DomainException(ErrorCode.PESO_FUERA_DE_RANGO);
        }
        boolean atipico = pesoKg.compareTo(limits.atipicoMinKg()) < 0
                || pesoKg.compareTo(limits.atipicoMaxKg()) > 0;
        if (atipico && !confirmarAtipico) {
            throw new DomainException(ErrorCode.PESO_ATIPICO_SIN_CONFIRMACION);
        }
    }
}
