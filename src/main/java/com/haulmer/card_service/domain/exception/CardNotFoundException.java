package com.haulmer.card_service.domain.exception;

public class CardNotFoundException extends DomainException {
    public CardNotFoundException(String id) {
        super("CARD_NOT_FOUND", "Tarjeta no encontrada con id: " + id);
    }
}
