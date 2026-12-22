package com.co.bank.credit.loan_origination_system.survey.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.persistence.AuditableJpaEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "surveys")
public class SurveyJpaEntity extends AuditableJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    UUID id;

    @Column(name = "loan_application_id", nullable = false, unique = true)
    UUID loanApplicationId;

    @Column(name = "customer_id", nullable = false)
    UUID customerId;

    @Column(name = "closing_status", length = 20, nullable = false)
    String closingStatus;

    @Column(name = "rating", nullable = false)
    int rating;

    @Column(name = "comment", length = 500)
    String comment;

    @Column(name = "answered_at", nullable = false)
    Instant answeredAt;

    protected SurveyJpaEntity() {
    }
}
