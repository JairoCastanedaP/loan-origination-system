package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "loan_application_status_history",
        indexes = @Index(name = "ix_status_history_application", columnList = "loan_application_id, occurred_on"))
public class StatusHistoryJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    UUID id;

    @Column(name = "loan_application_id", nullable = false)
    UUID loanApplicationId;

    @Column(name = "application_number", length = 15, nullable = false)
    String applicationNumber;

    @Column(name = "from_status", length = 20, nullable = false)
    String fromStatus;

    @Column(name = "to_status", length = 20, nullable = false)
    String toStatus;

    @Column(name = "occurred_on", nullable = false)
    Instant occurredOn;

    protected StatusHistoryJpaEntity() {
    }
}
