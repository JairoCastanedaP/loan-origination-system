package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "CancellationRequest", description = "Cancelación por el cliente (RF-18)")
public record CancellationRequest(
        @Schema(example = "Encontré otra oferta")
        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 500, message = "El motivo no debe superar {max} caracteres")
        String reason) {
}
