package com.haulmer.card_service.infrastructure.persistence;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Persistable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad JPA que mapea la tabla cards en base de datos. Esta clase vive solo
 * en infraestructura — el dominio nunca la ve. Aquí guardo el PAN cifrado, que
 * el dominio no maneja directamente. Implemento Persistable para que Hibernate
 * siempre haga INSERT, ya que el UUID lo genero en el dominio — no aquí.
 */
@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardJpaEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    /**
     * PAN cifrado con AES-256-GCM — nunca se almacena en claro
     */
    @Column(name = "pan_encrypted", nullable = false)
    private String panEncrypted;

    /**
     * Últimos 4 dígitos en claro para permitir búsquedas
     */
    @Column(name = "last4", nullable = false, length = 4)
    private String last4;

    @Column(name = "expiration_month", nullable = false)
    private Integer expirationMonth;

    @Column(name = "expiration_year", nullable = false)
    private Integer expirationYear;

    @Column(name = "cardholder_name", nullable = false)
    private String cardholderName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Le digo a Hibernate que esta entidad siempre es nueva — siempre INSERT
    @Transient
    @Builder.Default
    private boolean isNew = true;

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
