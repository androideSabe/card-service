package com.haulmer.card_service.infrastructure.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio Spring Data JPA El domain nunca lo ve, solo lo usa el adaptador
 * de persistencia.
 */
public interface CardJpaRepository extends JpaRepository<CardJpaEntity, UUID> {

    /**
     * Busco tarjetas por los últimos 4 dígitos del PAN
     */
    List<CardJpaEntity> findByLast4(String last4);

    /**
     * Primera página ordenada por fecha de creación e ID para estabilidad del
     * cursor. Uso LIMIT para no traer toda la tabla de golpe.
     */
    @Query("SELECT c FROM CardJpaEntity c ORDER BY c.createdAt ASC, c.id ASC LIMIT :limit")
    List<CardJpaEntity> findFirstPage(@Param("limit") int limit);

    /**
     * Página siguiente usando cursor porque no recorre filas anteriores, parte
     * desde donde quedó.
     */
    @Query("""
        SELECT c FROM CardJpaEntity c
        WHERE c.createdAt > (SELECT c2.createdAt FROM CardJpaEntity c2 WHERE c2.id = :cursorId)
           OR (c.createdAt = (SELECT c2.createdAt FROM CardJpaEntity c2 WHERE c2.id = :cursorId)
              AND c.id > :cursorId)
        ORDER BY c.createdAt ASC, c.id ASC
        LIMIT :limit
        """)
    List<CardJpaEntity> findAfterCursor(@Param("cursorId") UUID cursorId, @Param("limit") int limit);
}
