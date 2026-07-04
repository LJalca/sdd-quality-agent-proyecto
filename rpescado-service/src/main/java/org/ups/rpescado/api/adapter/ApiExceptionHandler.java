package org.ups.rpescado.api.adapter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.ups.rpescado.api.generated.model.ErrorResponse;
import org.ups.rpescado.domain.exception.DomainException;
import org.ups.rpescado.domain.exception.ErrorCode;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(DomainException ex) {
        ErrorResponse body = new ErrorResponse()
                .codigo(ex.getCode().name())
                .mensaje(ex.getMessage());
        return ResponseEntity.status(mapStatus(ex.getCode())).body(body);
    }

    static HttpStatus mapStatus(ErrorCode code) {
        return switch (code) {
            case DESCARGA_NO_ENCONTRADA -> HttpStatus.NOT_FOUND;
            case PESO_INVALIDO, PESO_FUERA_DE_RANGO -> HttpStatus.BAD_REQUEST;
            case PESO_ATIPICO_SIN_CONFIRMACION -> HttpStatus.UNPROCESSABLE_ENTITY;
            case DESCARGA_NO_ACTIVA, DESCARGA_YA_FINALIZADA, CAJA_DUPLICADA -> HttpStatus.CONFLICT;
        };
    }
}
