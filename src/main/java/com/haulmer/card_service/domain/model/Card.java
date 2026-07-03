package com.haulmer.card_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Card {

    private final UUID id;
    private final String last4;
    private final int expirationMonth;
    private final int expirationYear;
    private final String cardholderName;
    private final LocalDateTime createdAt;

    /**
     * Constructor con parametros
     * @param id
     * @param last4
     * @param expirationMonth
     * @param expirationYear
     * @param cardholderName
     * @param createdAt
     */
    public Card(UUID id, String last4, int expirationMonth,
            int expirationYear, String cardholderName, LocalDateTime createdAt) {
        this.id = id;
        this.last4 = last4;
        this.expirationMonth = expirationMonth;
        this.expirationYear = expirationYear;
        this.cardholderName = cardholderName;
        this.createdAt = createdAt;
    }

    
    public UUID getId() {
        return id;
    }

    public String getLast4() {
        return last4;
    }

    public int getExpirationMonth() {
        return expirationMonth;
    }

    public int getExpirationYear() {
        return expirationYear;
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
