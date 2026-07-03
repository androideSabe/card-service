package com.haulmer.card_service.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * 
 * Representa los datos que recibo desde el cliente para crear una tarjeta.
 * Aplico validaciones antes de que lleguen al domain, si algo falla aquí, no llega al servicio.
 * @param pan número de tarjeta entre 13 y 19 dígitos, se valida con Luhn en el dominio
 * @param expirationMonth mes de vencimiento de la tarjeta (1-12)
 * @param expirationYear año de vencimiento de la tarjeta
 * @param cardholderName nombre del titular de la tarjeta
 */
public record CreateCardRequest(
        @NotBlank(message = "PAN is required")
        @Pattern(regexp = "\\d{13,19}", message = "PAN must contain between 13 and 19 digits")
        String pan,
        @NotNull(message = "Expiration month is required")
        @Min(value = 1, message = "Month must be between 1 and 12")
        @Max(value = 12, message = "Month must be between 1 and 12")
        Integer expirationMonth,
        @NotNull(message = "Expiration year is required")
        Integer expirationYear,
        @NotBlank(message = "Cardholder name is required")
        String cardholderName
        ) {

}
