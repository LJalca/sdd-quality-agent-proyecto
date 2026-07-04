package org.ups.rpescado.domain.exception;

public enum ErrorCode {
    DESCARGA_NO_ENCONTRADA("La descarga indicada no existe"),
    DESCARGA_NO_ACTIVA("La descarga no está activa"),
    DESCARGA_YA_FINALIZADA("La descarga ya está finalizada"),
    PESO_INVALIDO("El peso debe ser mayor que cero"),
    PESO_FUERA_DE_RANGO("El peso está fuera del rango permitido"),
    PESO_ATIPICO_SIN_CONFIRMACION("Peso atípico; requiere confirmación explícita"),
    CAJA_DUPLICADA("El número de caja ya fue registrado en esta descarga");

    private final String defaultMessage;

    ErrorCode(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
