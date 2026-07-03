package com.haulmer.card_service.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.haulmer.card_service.domain.model.Card;
import com.haulmer.card_service.domain.model.CardToSave;
import com.haulmer.card_service.domain.port.out.CardRepositoryPort;
import com.haulmer.card_service.domain.port.out.PanEncryptionPort;

import lombok.RequiredArgsConstructor;

/**
 * Adaptador de persistencia, implementa el puerto de salida CardRepositoryPort.
 * Es el único lugar donde ocurre el cifrado del PAN antes de guardar en BD, y
 * el descifrado al leer. El dominio nunca ve el PAN cifrado
 */
@Component
@RequiredArgsConstructor
public class CardPersistenceAdapter implements CardRepositoryPort {

    private final CardJpaRepository cardJpaRepository;
    private final IdempotencyJpaRepository idempotencyJpaRepository;
    private final PanEncryptionPort panEncryption;

    @Override
    public Card save(CardToSave cardToSave) {
        CardJpaEntity entity = new CardJpaEntity();
        entity.setId(cardToSave.id());
        entity.setPanEncrypted(panEncryption.encrypt(cardToSave.pan()));
        entity.setLast4(cardToSave.last4());
        entity.setExpirationMonth(cardToSave.expirationMonth());
        entity.setExpirationYear(cardToSave.expirationYear());
        entity.setCardholderName(cardToSave.cardholderName());
        entity.setCreatedAt(cardToSave.createdAt());

        // persist() fuerza inserción — evita el merge de Hibernate con UUID preexistente
        return toDomain(cardJpaRepository.saveAndFlush(entity));
    }

    @Override
    public Optional<Card> findById(UUID id) {
        return cardJpaRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public List<Card> findFirstPage(int limit) {
        return cardJpaRepository.findFirstPage(limit)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Card> findAfterCursor(UUID cursorId, int limit) {
        return cardJpaRepository.findAfterCursor(cursorId, limit)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Card> findByLast4(String last4) {
        return cardJpaRepository.findByLast4(last4)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<UUID> findCardIdByIdempotencyKey(String idempotencyKey) {
        return idempotencyJpaRepository
                .findByIdempotencyKey(idempotencyKey)
                .map(entity -> entity.getCardId());
    }

    @Override
    public void saveIdempotencyKey(String idempotencyKey, UUID cardId) {
        IdempotencyJpaEntity record = new IdempotencyJpaEntity();
        record.setIdempotencyKey(idempotencyKey);
        record.setCardId(cardId);
        idempotencyJpaRepository.save(record);
    }

    /**
     * Convierto la entidad JPA a modelo de dominio. El dominio recibe un Card
     * limpio — sin detalles de persistencia ni cifrado.
     */
    private Card toDomain(CardJpaEntity entity) {
        return new Card(
                entity.getId(),
                entity.getLast4(),
                entity.getExpirationMonth(),
                entity.getExpirationYear(),
                entity.getCardholderName(),
                entity.getCreatedAt()
        );
    }
}
