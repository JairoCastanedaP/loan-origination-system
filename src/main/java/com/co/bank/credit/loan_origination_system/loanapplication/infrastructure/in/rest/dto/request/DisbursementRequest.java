package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "DisbursementRequest", description = "Registro del desembolso (RF-17)")
public record DisbursementRequest(
        @Schema(example = "operaciones-01")
        @NotBlank(message = "Quién desembolsa es obligatorio")
        String disbursedBy) {
}
