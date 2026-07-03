package com.haulmer.card_service.infrastructure.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data para las claves de idempotencia. Busca por key
 */
public interface IdempotencyJpaRepository extends JpaRepository<IdempotencyJpaEntity, String> {

    Optional<IdempotencyJpaEntity> findByIdempotencyKey(String idempotencyKey);
}
