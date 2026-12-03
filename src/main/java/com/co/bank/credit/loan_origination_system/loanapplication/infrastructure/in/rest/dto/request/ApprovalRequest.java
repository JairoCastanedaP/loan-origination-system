package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "ApprovalRequest", description = "Aprobación del analista o del comité (RF-15)")
public record ApprovalRequest(
        @Schema(example = "analista-01")
        @NotBlank(message = "Quién decide es obligatorio")
        String decidedBy,

        @Schema(description = "Obligatoria si la recomendación automática fue REJECT (RN-09a)",
                example = "Cliente con codeudor solvente")
        @Size(max = 500, message = "La justificación no debe superar {max} caracteres")
        String justification) {
}
