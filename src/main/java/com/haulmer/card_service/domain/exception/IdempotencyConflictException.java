package com.haulmer.card_service.domain.exception;

public class IdempotencyConflictException extends DomainException {

    public IdempotencyConflictException(String message) {
        super("IDEMPOTENCY_CONFLICT", message);
    }
}
