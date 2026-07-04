package org.ups.rpescado.api.adapter;

import org.springframework.stereotype.Service;
import org.ups.rpescado.api.generated.DescargasApiDelegate;
import org.ups.rpescado.api.generated.model.DescargaResponse;
import org.ups.rpescado.api.generated.model.EstadoDescarga;
import org.ups.rpescado.api.generated.model.IniciarDescargaRequest;
import org.ups.rpescado.api.generated.model.TurnoOperativo;
import org.ups.rpescado.application.usecase.FinalizarDescargaUseCase;
import org.ups.rpescado.application.usecase.IniciarDescargaUseCase;
import org.ups.rpescado.application.usecase.ObtenerDescargaUseCase;
import org.ups.rpescado.domain.model.DescargaCamion;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class DescargasApiDelegateImpl implements DescargasApiDelegate {

    private final IniciarDescargaUseCase iniciarDescargaUseCase;
    private final ObtenerDescargaUseCase obtenerDescargaUseCase;
    private final FinalizarDescargaUseCase finalizarDescargaUseCase;

    public DescargasApiDelegateImpl(
            IniciarDescargaUseCase iniciarDescargaUseCase,
            ObtenerDescargaUseCase obtenerDescargaUseCase,
            FinalizarDescargaUseCase finalizarDescargaUseCase) {
        this.iniciarDescargaUseCase = iniciarDescargaUseCase;
        this.obtenerDescargaUseCase = obtenerDescargaUseCase;
        this.finalizarDescargaUseCase = finalizarDescargaUseCase;
    }

    @Override
    public ResponseEntity<DescargaResponse> iniciarDescarga(IniciarDescargaRequest request) {
        DescargaCamion descarga = iniciarDescargaUseCase.execute(
                request.getIdentificadorCamion(),
                request.getOperadorId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(descarga));
    }

    @Override
    public ResponseEntity<DescargaResponse> obtenerDescarga(UUID descargaId) {
        return ResponseEntity.ok(toResponse(obtenerDescargaUseCase.execute(descargaId)));
    }

    @Override
    public ResponseEntity<DescargaResponse> finalizarDescarga(UUID descargaId) {
        return ResponseEntity.ok(toResponse(finalizarDescargaUseCase.execute(descargaId)));
    }

    static DescargaResponse toResponse(DescargaCamion descarga) {
        return new DescargaResponse()
                .id(descarga.id())
                .identificadorCamion(descarga.identificadorCamion())
                .fechaInicio(OffsetDateTime.ofInstant(descarga.fechaInicio(), ZoneOffset.UTC))
                .turno(TurnoOperativo.fromValue(descarga.turno().name()))
                .estado(EstadoDescarga.fromValue(descarga.estado().name()))
                .operadorInicio(descarga.operadorInicio());
    }
}
