package com.haulmer.card_service.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Clase usada para crear una tarjeta nueva Lleva el PAN completo para que la
 * infra pueda cifrarlo separado del modelo Card que nunca expone el PAN
 */
public record CardToSave(
        UUID id,
        String pan,
        String last4,
        int expirationMonth,
        int expirationYear,
        String cardholderName,
        LocalDateTime createdAt
        ) {

}
