package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Instant;

@Embeddable
public class SubmittedRequirementJpa {

    @Column(name = "requirement_type", length = 30, nullable = false)
    String type;

    @Column(name = "document_reference", length = 300, nullable = false)
    String documentReference;

    @Column(name = "submitted_at", nullable = false)
    Instant submittedAt;

    protected SubmittedRequirementJpa() {
    }

    SubmittedRequirementJpa(String type, String documentReference, Instant submittedAt) {
        this.type = type;
        this.documentReference = documentReference;
        this.submittedAt = submittedAt;
    }
}
