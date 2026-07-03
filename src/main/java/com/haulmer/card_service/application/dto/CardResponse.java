package com.haulmer.card_service.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Representa la respuesta que devuelvo al cliente despues de crear o consultar
 * una tarjeta. Nunca se expone el PAN completo, solo los últimos 4 dígitos
 * @param id identificador único de la tarjeta generado en el dominio
 * @param last4 últimos 4 dígitos del PAN, único dato del número de tarjeta que
 * muestro
 * @param expirationMonth mes de vencimiento de la tarjeta
 * @param expirationYear año de vencimiento de la tarjeta
 * @param cardholderName nombre del titular de la tarjeta
 * @param createdAt fecha y hora en que se registró la tarjeta
 */
public record CardResponse(
        UUID id,
        String last4,
        Integer expirationMonth,
        Integer expirationYear,
        String cardholderName,
        LocalDateTime createdAt
        ) {

}
