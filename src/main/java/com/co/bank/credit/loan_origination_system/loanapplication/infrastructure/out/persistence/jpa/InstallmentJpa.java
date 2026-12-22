package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
public class InstallmentJpa {

    @Column(name = "installment_number", nullable = false)
    int number;

    @Column(name = "due_date", nullable = false)
    LocalDate dueDate;

    @Column(name = "payment", precision = 15, scale = 2, nullable = false)
    BigDecimal payment;

    @Column(name = "principal", precision = 15, scale = 2, nullable = false)
    BigDecimal principal;

    @Column(name = "interest", precision = 15, scale = 2, nullable = false)
    BigDecimal interest;

    @Column(name = "balance", precision = 15, scale = 2, nullable = false)
    BigDecimal balance;

    protected InstallmentJpa() {
    }

    InstallmentJpa(int number, LocalDate dueDate, BigDecimal payment, BigDecimal principal, BigDecimal interest,
                   BigDecimal balance) {
        this.number = number;
        this.dueDate = dueDate;
        this.payment = payment;
        this.principal = principal;
        this.interest = interest;
        this.balance = balance;
    }
}
