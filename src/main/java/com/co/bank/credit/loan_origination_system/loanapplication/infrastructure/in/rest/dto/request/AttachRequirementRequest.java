package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "AttachRequirementRequest", description = "Documento cargado para un requisito (RF-06)")
public record AttachRequirementRequest(
        @Schema(example = "IDENTITY_DOCUMENT",
                allowableValues = {"IDENTITY_DOCUMENT", "EMPLOYMENT_CERTIFICATE", "PAY_STUBS", "BANK_STATEMENTS",
                        "VEHICLE_QUOTE"})
        @NotBlank(message = "El tipo de requisito es obligatorio")
        String requirementType,

        @Schema(description = "Referencia del archivo almacenado", example = "docs/cc-1020304750.pdf")
        @NotBlank(message = "La referencia del documento es obligatoria")
        @Size(max = 300, message = "La referencia no debe superar {max} caracteres")
        String documentReference) {
}
