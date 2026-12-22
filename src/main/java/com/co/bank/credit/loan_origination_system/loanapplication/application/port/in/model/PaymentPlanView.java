package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.amortization.Installment;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.amortization.PaymentPlan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PaymentPlanView(
        BigDecimal monthlyInstallment,
        BigDecimal totalPayment,
        BigDecimal totalInterest,
        List<InstallmentView> installments) {

    public record InstallmentView(int number, LocalDate dueDate, BigDecimal payment, BigDecimal principal,
                                  BigDecimal interest, BigDecimal balance) {

        static InstallmentView from(Installment installment) {
            return new InstallmentView(installment.number(), installment.dueDate(),
                    installment.payment().getAmount(), installment.principal().getAmount(),
                    installment.interest().getAmount(), installment.balance().getAmount());
        }
    }

    public static PaymentPlanView from(PaymentPlan plan) {
        return new PaymentPlanView(
                plan.monthlyInstallment().getAmount(),
                plan.totalPayment().getAmount(),
                plan.totalInterest().getAmount(),
                plan.getInstallments().stream().map(InstallmentView::from).toList());
    }
}
