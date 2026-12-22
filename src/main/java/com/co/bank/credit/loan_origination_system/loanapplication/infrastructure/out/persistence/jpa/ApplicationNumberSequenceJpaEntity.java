package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Último consecutivo usado en cada año para el número de solicitud (RF-05).
 */
@Entity
@Table(name = "application_number_sequences")
public class ApplicationNumberSequenceJpaEntity {

    @Id
    @Column(name = "sequence_year", nullable = false)
    Integer year;

    // LAST_VALUE es palabra reservada en MySQL 8 (función de ventana): las comillas invertidas hacen que
    // Hibernate la cite según el dialecto ("last_value" en PostgreSQL, `last_value` en MySQL).
    @Column(name = "`last_value`", nullable = false)
    int lastValue;

    protected ApplicationNumberSequenceJpaEntity() {
    }

    ApplicationNumberSequenceJpaEntity(Integer year, int lastValue) {
        this.year = year;
        this.lastValue = lastValue;
    }
}
