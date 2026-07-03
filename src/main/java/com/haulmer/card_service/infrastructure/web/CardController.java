package com.haulmer.card_service.infrastructure.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.haulmer.card_service.application.dto.CardResponse;
import com.haulmer.card_service.application.dto.CreateCardRequest;
import com.haulmer.card_service.application.dto.PagedCardsResponse;
import com.haulmer.card_service.domain.model.Card;
import com.haulmer.card_service.domain.port.in.CardUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Adaptador de entrada HTTP recibe las peticiones REST y las delega al caso
 * solo traduce HTTP a dominio y dominio a HTTP.
 */
@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardUseCase cardUseCase;

    /**
     * Crea una tarjeta nueva. Si viene el header Idempotency-Key, garantizo que
     * requests repetidos devuelven la misma tarjeta sin crear duplicados.
     */
    @PostMapping
    public ResponseEntity<CardResponse> createCard(
            @Valid @RequestBody CreateCardRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {

        Card card = cardUseCase.createCard(
                request.pan(),
                request.expirationMonth(),
                request.expirationYear(),
                request.cardholderName(),
                idempotencyKey
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(card));
    }

    /**
     * Obtiene una tarjeta por su ID único 
     */
    @GetMapping("/{id}")
    public ResponseEntity<CardResponse> getCard(@PathVariable UUID id) {
        Card card = cardUseCase.findById(id);
        return ResponseEntity.ok(toResponse(card));
    }

    /**
     * Lista tarjetas con paginación por cursor
     */
    @GetMapping
    public ResponseEntity<PagedCardsResponse> listCards(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String cursor) {

        List<Card> cards = cardUseCase.listCards(limit + 1, cursor);

        boolean hasMore = cards.size() > limit;
        List<Card> page = hasMore ? cards.subList(0, limit) : cards;
        String nextCursor = hasMore ? page.get(page.size() - 1).getId().toString() : null;

        return ResponseEntity.ok(new PagedCardsResponse(
                page.stream().map(this::toResponse).toList(),
                nextCursor,
                hasMore
        ));
    }

    /**
     * Busca tarjetas por los últimos 4 dígitos del PAN 
     */
    @GetMapping(":search")
    public ResponseEntity<List<CardResponse>> searchCards(@RequestParam String last4) {
        List<CardResponse> results = cardUseCase.searchByLast4(last4)
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(results);
    }

    /**
     * Convierto el modelo de dominio a DTO de respuesta. El controller nunca
     * devuelve modelos de dominio directamente.
     */
    private CardResponse toResponse(Card card) {
        return new CardResponse(
                card.getId(),
                card.getLast4(),
                card.getExpirationMonth(),
                card.getExpirationYear(),
                card.getCardholderName(),
                card.getCreatedAt()
        );
    }
}
