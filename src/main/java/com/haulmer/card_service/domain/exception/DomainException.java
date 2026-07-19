package com.haulmer.card_service.domain.exception;

/**
 * Excepción base para todas las reglas de negocio del dominio. Errores de
 * negocio no de java
 */
public class DomainException extends RuntimeException {

    private final String errorCode;

    protected DomainException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
