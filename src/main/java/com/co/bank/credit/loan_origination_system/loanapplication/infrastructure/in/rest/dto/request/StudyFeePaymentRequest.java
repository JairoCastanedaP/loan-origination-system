package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(name = "StudyFeePaymentRequest", description = "Pago de la tarifa de estudio (RF-08)")
public record StudyFeePaymentRequest(
        @Schema(description = "Debe ser igual a la tarifa del producto (RN-03)", example = "80000")
        @NotNull(message = "El valor pagado es obligatorio")
        @Positive(message = "El valor pagado debe ser mayor que cero")
        BigDecimal amount,

        @Schema(example = "PSE-20261202-0001")
        @NotBlank(message = "La referencia del pago es obligatoria")
        @Size(max = 100, message = "La referencia no debe superar {max} caracteres")
        String paymentReference) {
}
