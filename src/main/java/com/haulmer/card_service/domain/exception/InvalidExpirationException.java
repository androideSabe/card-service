package com.haulmer.card_service.domain.exception;

public class InvalidExpirationException extends DomainException {

    public InvalidExpirationException(String message) {
        super("INVALID_EXPIRATION", message);
    }
}
