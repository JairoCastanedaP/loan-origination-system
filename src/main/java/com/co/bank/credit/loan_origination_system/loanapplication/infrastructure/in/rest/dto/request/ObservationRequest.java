package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "ObservationRequest", description = "Observación del analista (RF-11)")
public record ObservationRequest(
        @Schema(example = "El certificado laboral tiene más de 30 días")
        @NotBlank(message = "La descripción es obligatoria")
        @Size(min = 5, max = 500, message = "La descripción debe tener entre {min} y {max} caracteres")
        String description) {
}
