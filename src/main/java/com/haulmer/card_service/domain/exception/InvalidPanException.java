package com.haulmer.card_service.domain.exception;


public class InvalidPanException extends DomainException {
    public InvalidPanException(String message) {
        super("INVALID_PAN", message);
    }
}