package com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "CustomerResponse", description = "Cliente registrado")
public record CustomerResponse(
        UUID id,
        @Schema(example = "CC") String documentType,
        @Schema(example = "1020304750") String documentNumber,
        @Schema(example = "Laura Marcela") String firstName,
        @Schema(example = "Gómez Rincón") String lastName,
        @Schema(example = "Laura Marcela Gómez Rincón") String fullName,
        @Schema(example = "laura.gomez@example.com") String email,
        @Schema(example = "3001234567") String phone,
        @Schema(example = "5000000.00") BigDecimal monthlyIncome,
        @Schema(example = "COP") String currency) {
}
