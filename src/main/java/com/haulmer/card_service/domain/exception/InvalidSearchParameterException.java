package com.haulmer.card_service.domain.exception;

public class InvalidSearchParameterException extends DomainException {
    public InvalidSearchParameterException(String message) {
        super("INVALID_SEARCH_PARAMETER", message);
    }
}