package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

@Schema(name = "CreditProductResponse", description = "Producto de crédito")
public record CreditProductResponse(
        UUID id,
        @Schema(example = "Libre inversión") String name,
        @Schema(example = "PERSONAL_LOAN") String type,
        @Schema(description = "Tasa efectiva anual en porcentaje", example = "24.0000") BigDecimal annualInterestRate,
        @Schema(example = "1000000.00") BigDecimal minAmount,
        @Schema(example = "100000000.00") BigDecimal maxAmount,
        @Schema(example = "12") int minTermMonths,
        @Schema(example = "60") int maxTermMonths,
        @Schema(example = "80000.00") BigDecimal studyFee,
        Set<String> requiredRequirements,
        @Schema(example = "true") boolean active) {
}
