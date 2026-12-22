package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.persistence.AuditableJpaEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Solicitud de crédito en PostgreSQL. Las partes opcionales del agregado (pago, evaluación, decisión,
 * desembolso) son columnas que quedan en NULL mientras no existan; las listas son tablas hijas.
 */
@Entity
@Table(name = "loan_applications", indexes = {
        @Index(name = "ix_loan_applications_customer_product", columnList = "customer_id, credit_product_id"),
        @Index(name = "ix_loan_applications_status", columnList = "status")})
public class LoanApplicationJpaEntity extends AuditableJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    UUID id;

    @Column(name = "application_number", length = 15, nullable = false, unique = true)
    String applicationNumber;

    @Column(name = "customer_id", nullable = false)
    UUID customerId;

    @Column(name = "credit_product_id", nullable = false)
    UUID creditProductId;

    @Column(name = "requested_amount", precision = 15, scale = 2, nullable = false)
    BigDecimal requestedAmount;

    @Column(name = "term_months", nullable = false)
    int termMonths;

    @Column(name = "annual_interest_rate", precision = 7, scale = 4, nullable = false)
    BigDecimal annualInterestRate;

    @Column(name = "study_fee", precision = 15, scale = 2, nullable = false)
    BigDecimal studyFee;

    @Column(name = "status", length = 20, nullable = false)
    String status;

    @ElementCollection
    @CollectionTable(name = "loan_application_required_requirements",
            joinColumns = @JoinColumn(name = "loan_application_id"))
    @Column(name = "requirement_type", length = 30, nullable = false)
    Set<String> requiredRequirements = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "loan_application_requirements", joinColumns = @JoinColumn(name = "loan_application_id"))
    List<SubmittedRequirementJpa> requirements = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "loan_application_observations", joinColumns = @JoinColumn(name = "loan_application_id"))
    @OrderBy("createdAt")
    List<ObservationJpa> observations = new ArrayList<>();

    // ---------------------------------------------------------------- pago del estudio
    @Column(name = "payment_amount", precision = 15, scale = 2)
    BigDecimal paymentAmount;

    @Column(name = "payment_reference", length = 100)
    String paymentReference;

    @Column(name = "paid_at")
    Instant paidAt;

    // ---------------------------------------------------------------- evaluación de riesgo
    @Column(name = "risk_score")
    Integer riskScore;

    @Column(name = "risk_monthly_installment", precision = 15, scale = 2)
    BigDecimal riskMonthlyInstallment;

    @Column(name = "risk_monthly_income", precision = 15, scale = 2)
    BigDecimal riskMonthlyIncome;

    @Column(name = "risk_payment_capacity_ratio", precision = 9, scale = 4)
    BigDecimal riskPaymentCapacityRatio;

    @Column(name = "risk_recommendation", length = 10)
    String riskRecommendation;

    /** Motivos de la recomendación separados por coma. */
    @Column(name = "risk_reasons", length = 200)
    String riskReasons;

    @Column(name = "risk_assessed_at")
    Instant riskAssessedAt;

    // ---------------------------------------------------------------- decisión
    @Column(name = "decision_approved")
    Boolean decisionApproved;

    @Column(name = "decided_by", length = 100)
    String decidedBy;

    @Column(name = "decision_by_committee")
    Boolean decisionByCommittee;

    @Column(name = "decision_follows_recommendation")
    Boolean decisionFollowsRecommendation;

    @Column(name = "decision_justification", length = 500)
    String decisionJustification;

    @Column(name = "decided_at")
    Instant decidedAt;

    // ---------------------------------------------------------------- plan de pagos
    @ElementCollection
    @CollectionTable(name = "loan_application_installments", joinColumns = @JoinColumn(name = "loan_application_id"))
    @OrderBy("number")
    List<InstallmentJpa> installments = new ArrayList<>();

    // ---------------------------------------------------------------- desembolso y cancelación
    @Column(name = "disbursed_amount", precision = 15, scale = 2)
    BigDecimal disbursedAmount;

    @Column(name = "disbursed_by", length = 100)
    String disbursedBy;

    @Column(name = "disbursed_at")
    Instant disbursedAt;

    @Column(name = "cancellation_reason", length = 500)
    String cancellationReason;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    protected LoanApplicationJpaEntity() {
    }
}
