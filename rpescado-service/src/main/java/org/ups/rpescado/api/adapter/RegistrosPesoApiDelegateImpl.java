package org.ups.rpescado.api.adapter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.ups.rpescado.api.generated.RegistrosPesoApiDelegate;
import org.ups.rpescado.api.generated.model.RegistrarPesoRequest;
import org.ups.rpescado.api.generated.model.RegistroPesoListResponse;
import org.ups.rpescado.api.generated.model.RegistroPesoResponse;
import org.ups.rpescado.api.generated.model.TurnoOperativo;
import org.ups.rpescado.application.usecase.ListarRegistrosPesoUseCase;
import org.ups.rpescado.application.usecase.RegistrarPesoCajaUseCase;
import org.ups.rpescado.domain.model.RegistroPesoCaja;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
public class RegistrosPesoApiDelegateImpl implements RegistrosPesoApiDelegate {

    private final RegistrarPesoCajaUseCase registrarPesoCajaUseCase;
    private final ListarRegistrosPesoUseCase listarRegistrosPesoUseCase;

    public RegistrosPesoApiDelegateImpl(
            RegistrarPesoCajaUseCase registrarPesoCajaUseCase,
            ListarRegistrosPesoUseCase listarRegistrosPesoUseCase) {
        this.registrarPesoCajaUseCase = registrarPesoCajaUseCase;
        this.listarRegistrosPesoUseCase = listarRegistrosPesoUseCase;
    }

    @Override
    public ResponseEntity<RegistroPesoResponse> registrarPesoCaja(
            UUID descargaId,
            RegistrarPesoRequest request) {
        boolean confirmar = Boolean.TRUE.equals(request.getConfirmarAtipico());
        RegistroPesoCaja registro = registrarPesoCajaUseCase.execute(
                descargaId,
                request.getNumeroCaja(),
                BigDecimal.valueOf(request.getPesoKg()),
                request.getOperadorId(),
                confirmar
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(registro));
    }

    @Override
    public ResponseEntity<RegistroPesoListResponse> listarRegistrosPeso(UUID descargaId) {
        List<RegistroPesoResponse> registros = listarRegistrosPesoUseCase.execute(descargaId).stream()
                .map(RegistrosPesoApiDelegateImpl::toResponse)
                .toList();
        RegistroPesoListResponse body = new RegistroPesoListResponse()
                .descargaId(descargaId)
                .total(registros.size())
                .registros(registros);
        return ResponseEntity.ok(body);
    }

    static RegistroPesoResponse toResponse(RegistroPesoCaja registro) {
        return new RegistroPesoResponse()
                .id(registro.id())
                .descargaId(registro.descargaId())
                .numeroCaja(registro.numeroCaja())
                .pesoKg(registro.pesoKg().doubleValue())
                .fechaRegistro(OffsetDateTime.ofInstant(registro.fechaRegistro(), ZoneOffset.UTC))
                .turno(TurnoOperativo.fromValue(registro.turno().name()))
                .operadorId(registro.operadorId());
    }
}
