package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(name = "RiskAssessmentResponse",
        description = "Evaluación automática: cuota, capacidad de pago y recomendación")
public record RiskAssessmentResponse(
        @Schema(example = "750") int score,
        @Schema(example = "528744.37") BigDecimal monthlyInstallment,
        @Schema(example = "5000000.00") BigDecimal monthlyIncome,
        @Schema(description = "Cuota / ingreso", example = "0.1057") BigDecimal paymentCapacityRatio,
        @Schema(example = "APPROVE", allowableValues = {"APPROVE", "REJECT"}) String recommendation,
        @Schema(example = "[]") List<String> reasons,
        Instant assessedAt) {
}
