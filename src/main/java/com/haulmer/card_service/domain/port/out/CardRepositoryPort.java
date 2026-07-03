package com.haulmer.card_service.domain.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.haulmer.card_service.domain.model.Card;
import com.haulmer.card_service.domain.model.CardToSave;

public interface CardRepositoryPort {

    Card save(CardToSave cardToSave);

    Optional<Card> findById(UUID id);

    List<Card> findFirstPage(int limit);

    List<Card> findAfterCursor(UUID cursorId, int limit);

    List<Card> findByLast4(String last4);

    Optional<UUID> findCardIdByIdempotencyKey(String idempotencyKey);

    void saveIdempotencyKey(String idempotencyKey, UUID cardId);
}
