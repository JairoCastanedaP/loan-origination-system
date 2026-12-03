package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(name = "LoanApplicationCreatedResponse", description = "Solicitud creada en borrador")
public record LoanApplicationCreatedResponse(
        UUID id,
        @Schema(description = "Número legible (RF-05)", example = "LOS-2026-000001") String applicationNumber) {
}
