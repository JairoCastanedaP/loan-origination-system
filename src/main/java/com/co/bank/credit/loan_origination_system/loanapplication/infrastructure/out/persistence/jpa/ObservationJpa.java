package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Instant;
import java.util.UUID;

@Embeddable
public class ObservationJpa {

    @Column(name = "observation_id", nullable = false)
    UUID id;

    @Column(name = "description", length = 500, nullable = false)
    String description;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    @Column(name = "due_at", nullable = false)
    Instant dueAt;

    @Column(name = "resolved_at")
    Instant resolvedAt;

    protected ObservationJpa() {
    }

    ObservationJpa(UUID id, String description, Instant createdAt, Instant dueAt, Instant resolvedAt) {
        this.id = id;
        this.description = description;
        this.createdAt = createdAt;
        this.dueAt = dueAt;
        this.resolvedAt = resolvedAt;
    }
}
