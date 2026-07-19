package com.haulmer.card_service.domain.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.haulmer.card_service.domain.exception.CardNotFoundException;
import com.haulmer.card_service.domain.exception.IdempotencyConflictException;
import com.haulmer.card_service.domain.exception.InvalidExpirationException;
import com.haulmer.card_service.domain.exception.InvalidPanException;
import com.haulmer.card_service.domain.exception.InvalidSearchParameterException;
import com.haulmer.card_service.domain.model.Card;
import com.haulmer.card_service.domain.model.CardToSave;
import com.haulmer.card_service.domain.port.in.CardUseCase;
import com.haulmer.card_service.domain.port.out.CardRepositoryPort;

public class CardDomainService implements CardUseCase {

    private final CardRepositoryPort cardRepository;

    /**
     * Contructor -inyecto el repositorio como puerto de salida
     *
     * @param cardRepository
     */
    public CardDomainService(CardRepositoryPort cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Override
    public Card createCard(String pan, int expirationMonth, int expirationYear,
            String cardholderName, String idempotencyKey) {

        // Verifico si ya existe una tarjeta con esta clave de idempotencia
        // para evitar crear duplicados en caso de reintentos
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Optional<UUID> existingId = cardRepository.findCardIdByIdempotencyKey(idempotencyKey);
            if (existingId.isPresent()) {
                return cardRepository.findById(existingId.get())
                        .orElseThrow(() -> new IdempotencyConflictException(
                        "El registro de idempotencia apunta a una tarjeta inexistente"));
            }
        }

        // Valido el PAN con el algoritmo Luhn antes de cualquier operación
        if (!isValidLuhn(pan)) {
            throw new InvalidPanException("PAN inválido: no pasa la validación de Luhn");
        }

        // Valido que la tarjeta no este vencida
        validateExpiration(expirationMonth, expirationYear);

        // Extraigo los últimos 4 dígitos para búsquedas — el cifrado lo maneja la infraestructura
        String last4 = pan.substring(pan.length() - 4);

        // Armo el objeto con el PAN completo para que el adaptador pueda cifrarlo
        CardToSave cardToSave = new CardToSave(
                UUID.randomUUID(),
                pan,
                last4,
                expirationMonth,
                expirationYear,
                cardholderName,
                LocalDateTime.now()
        );

        Card saved = cardRepository.save(cardToSave);

        // Registro la clave de idempotencia asociada a la tarjeta recién creada
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            cardRepository.saveIdempotencyKey(idempotencyKey, saved.getId());
        }

        return saved;
    }

    @Override
    public Card findById(UUID id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id.toString()));
    }

    @Override
    public List<Card> listCards(int limit, String cursor) {
        int safeLimit = Math.min(limit, 100);
        if (cursor == null || cursor.isBlank()) {
            return cardRepository.findFirstPage(safeLimit);
        }
        return cardRepository.findAfterCursor(UUID.fromString(cursor), safeLimit);
    }

    @Override
    public List<Card> searchByLast4(String last4) {
        if (last4 == null || !last4.matches("\\d{4}")) {
            throw new InvalidSearchParameterException("last4 must be exactly 4 numeric digits");
        }
        return cardRepository.findByLast4(last4);
    }

    /**
     * Recorro los dígitos de derecha a izquierda, duplicando cada segundo
     * dígito Si la suma total es divisible por 10 el PAN es válido
     *
     * @param pan número de tarjeta a validar
     * @return true si el PAN es válido, false si no
     */
    private boolean isValidLuhn(String pan) {
        if (pan == null || !pan.matches("\\d{13,19}")) {
            return false;
        }
        int sum = 0;
        boolean alternate = false;
        for (int i = pan.length() - 1; i >= 0; i--) {
            int digit = pan.charAt(i) - '0';
            if (alternate) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    /**
     * Metodo que valida la fecha de expiración Usa último dia del mes de
     * expiración como fecha limite
     *
     * @param month
     * @param year
     */
    private void validateExpiration(int month, int year) {
        LocalDate expiration = LocalDate.of(year, month, 1)
                .plusMonths(1).minusDays(1);
        if (expiration.isBefore(LocalDate.now())) {
            throw new InvalidExpirationException("Card is expired");
        }
    }
}
