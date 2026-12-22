package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(name = "CreateLoanApplicationRequest", description = "Solicitud de crédito en borrador (RF-04)")
public record CreateLoanApplicationRequest(
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        @NotNull(message = "El cliente es obligatorio")
        UUID customerId,

        @Schema(example = "7c9e6679-7425-40de-944b-e07fc1f90ae7")
        @NotNull(message = "El producto es obligatorio")
        UUID creditProductId,

        @Schema(description = "Monto solicitado en COP", example = "10000000")
        @NotNull(message = "El monto es obligatorio")
        @Positive(message = "El monto debe ser mayor que cero")
        BigDecimal requestedAmount,

        @Schema(description = "Plazo en meses", example = "24")
        @NotNull(message = "El plazo es obligatorio")
        @Min(value = 1, message = "El plazo debe ser de al menos {value} mes")
        @Max(value = 360, message = "El plazo no puede superar {value} meses")
        Integer termMonths) {
}
