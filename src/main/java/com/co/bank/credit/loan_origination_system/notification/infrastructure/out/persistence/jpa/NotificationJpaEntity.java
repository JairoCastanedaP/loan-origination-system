package com.co.bank.credit.loan_origination_system.notification.infrastructure.out.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * El id del evento es la llave primaria: la base de datos también impide procesar dos veces el mismo
 * evento.
 */
@Entity
@Table(name = "customer_notifications",
        indexes = @Index(name = "ix_notifications_application", columnList = "loan_application_id"))
public class NotificationJpaEntity {

    @Id
    @Column(name = "event_id", nullable = false)
    UUID eventId;

    @Column(name = "loan_application_id", nullable = false)
    UUID loanApplicationId;

    @Column(name = "application_number", length = 15, nullable = false)
    String applicationNumber;

    @Column(name = "event_type", length = 60, nullable = false)
    String eventType;

    @Column(name = "message", length = 200, nullable = false)
    String message;

    @Column(name = "occurred_on", nullable = false)
    Instant occurredOn;

    @Column(name = "sent_at", nullable = false)
    Instant sentAt;

    protected NotificationJpaEntity() {
    }
}
