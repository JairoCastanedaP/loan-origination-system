package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(name = "PaymentPlanResponse", description = "Plan de pagos con cuota fija (RF-16)")
public record PaymentPlanResponse(
        @Schema(example = "528744.37") BigDecimal monthlyInstallment,
        @Schema(example = "12689864.88") BigDecimal totalPayment,
        @Schema(example = "2689864.88") BigDecimal totalInterest,
        List<InstallmentResponse> installments) {

    @Schema(name = "InstallmentResponse")
    public record InstallmentResponse(int number, LocalDate dueDate, BigDecimal payment, BigDecimal principal,
                                      BigDecimal interest, BigDecimal balance) {
    }
}
