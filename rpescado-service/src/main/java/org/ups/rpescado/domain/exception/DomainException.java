package org.ups.rpescado.domain.exception;

public class DomainException extends RuntimeException {

    private final ErrorCode code;

    public DomainException(ErrorCode code) {
        super(code.getDefaultMessage());
        this.code = code;
    }

    public DomainException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public ErrorCode getCode() {
        return code;
    }
}
