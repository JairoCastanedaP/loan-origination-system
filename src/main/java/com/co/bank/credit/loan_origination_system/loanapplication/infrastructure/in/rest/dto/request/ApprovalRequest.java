package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(name = "ApprovalRequest", description = "Aprobación del analista o del comité (RF-15). Quién decide se toma del token de acceso")
public record ApprovalRequest(
        @Schema(description = "Obligatoria si la recomendación automática fue REJECT (RN-09a)",
                example = "Cliente con codeudor solvente")
        @Size(max = 500, message = "La justificación no debe superar {max} caracteres")
        String justification) {
}
