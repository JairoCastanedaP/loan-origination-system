package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "RejectionRequest", description = "Negación de la solicitud (RF-15)")
public record RejectionRequest(
        @Schema(example = "analista-01")
        @NotBlank(message = "Quién decide es obligatorio")
        String decidedBy,

        @Schema(description = "Motivo de la negación (RN-09)", example = "Inconsistencias en el certificado laboral")
        @NotBlank(message = "El motivo es obligatorio")
        @Size(max = 500, message = "El motivo no debe superar {max} caracteres")
        String reason) {
}
