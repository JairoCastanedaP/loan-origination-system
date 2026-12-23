package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Fila de la tabla {@code outbox_messages}. El índice por {@code published_at} y {@code occurred_on} hace
 * rápida la consulta del relay: "los pendientes, del más antiguo al más reciente".
 */
@Entity
@Table(name = "outbox_messages",
        indexes = @Index(name = "ix_outbox_messages_pending", columnList = "published_at, occurred_on"))
public class OutboxMessageJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    UUID id;

    @Column(name = "destination", length = 120, nullable = false)
    String destination;

    @Column(name = "message_key", length = 120, nullable = false)
    String messageKey;

    @Column(name = "event_type", length = 80, nullable = false)
    String eventType;

    @Column(name = "payload", length = 4000, nullable = false)
    String payload;

    @Column(name = "trace_parent", length = 64)
    String traceParent;

    @Column(name = "occurred_on", nullable = false)
    Instant occurredOn;

    @Column(name = "attempts", nullable = false)
    int attempts;

    @Column(name = "last_error", length = 500)
    String lastError;

    @Column(name = "published_at")
    Instant publishedAt;

    protected OutboxMessageJpaEntity() {
    }
}
