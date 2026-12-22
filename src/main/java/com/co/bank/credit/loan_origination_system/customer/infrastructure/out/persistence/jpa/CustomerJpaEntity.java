package com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.persistence.AuditableJpaEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "customers",
        uniqueConstraints = @UniqueConstraint(name = "uk_customers_document",
                columnNames = {"document_type", "document_number"}))
public class CustomerJpaEntity extends AuditableJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    UUID id;

    @Column(name = "document_type", length = 2, nullable = false)
    String documentType;

    @Column(name = "document_number", length = 20, nullable = false)
    String documentNumber;

    @Column(name = "first_name", length = 60, nullable = false)
    String firstName;

    @Column(name = "last_name", length = 60, nullable = false)
    String lastName;

    @Column(name = "email", length = 254, nullable = false)
    String email;

    @Column(name = "phone", length = 10, nullable = false)
    String phone;

    @Column(name = "monthly_income", precision = 15, scale = 2, nullable = false)
    BigDecimal monthlyIncome;

    @Column(name = "currency", length = 3, nullable = false)
    String currency;

    protected CustomerJpaEntity() {
    }
}
