package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.persistence.AuditableJpaEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "credit_products")
public class CreditProductJpaEntity extends AuditableJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    UUID id;

    @Column(name = "name", length = 80, nullable = false)
    String name;

    @Column(name = "type", length = 20, nullable = false)
    String type;

    @Column(name = "annual_interest_rate", precision = 7, scale = 4, nullable = false)
    BigDecimal annualInterestRate;

    @Column(name = "min_amount", precision = 15, scale = 2, nullable = false)
    BigDecimal minAmount;

    @Column(name = "max_amount", precision = 15, scale = 2, nullable = false)
    BigDecimal maxAmount;

    @Column(name = "min_term_months", nullable = false)
    int minTermMonths;

    @Column(name = "max_term_months", nullable = false)
    int maxTermMonths;

    @Column(name = "study_fee", precision = 15, scale = 2, nullable = false)
    BigDecimal studyFee;

    @ElementCollection
    @CollectionTable(name = "credit_product_requirements", joinColumns = @JoinColumn(name = "credit_product_id"))
    @Column(name = "requirement_type", length = 30, nullable = false)
    Set<String> requiredRequirements = new HashSet<>();

    @Column(name = "active", nullable = false)
    boolean active;

    protected CreditProductJpaEntity() {
    }
}
