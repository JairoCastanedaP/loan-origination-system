package com.co.bank.credit.loan_origination_system.shared.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.Instant;

/**
 * Auditoría técnica común de las tablas: cuándo se creó y cuándo se modificó el registro.
 */
@MappedSuperclass
public abstract class AuditableJpaEntity {

    @Column(name = "record_created_at", nullable = false, updatable = false)
    private Instant recordCreatedAt;

    @Column(name = "record_updated_at")
    private Instant recordUpdatedAt;

    @PrePersist
    void prePersist() {
        recordCreatedAt = Instant.now();
        recordUpdatedAt = recordCreatedAt;
    }

    @PreUpdate
    void preUpdate() {
        recordUpdatedAt = Instant.now();
    }
}
