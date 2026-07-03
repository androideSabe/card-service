package com.haulmer.card_service.domain.port.in;

import java.util.List;
import java.util.UUID;

import com.haulmer.card_service.domain.model.Card;

public interface CardUseCase {

    Card createCard(String pan, int expirationMonth,
            int expirationYear, String cardholderName,
            String idempotencyKey);

    Card findById(UUID id);

    List<Card> listCards(int limit, String cursor);

    List<Card> searchByLast4(String last4);

}
