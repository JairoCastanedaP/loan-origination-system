package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Set;

@Schema(name = "CreateCreditProductRequest", description = "Condiciones de un producto de crédito (RF-03)")
public record CreateCreditProductRequest(
        @Schema(example = "Libre inversión")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre {min} y {max} caracteres")
        String name,

        @Schema(example = "PERSONAL_LOAN", allowableValues = {"PERSONAL_LOAN", "VEHICLE_LOAN"})
        @NotBlank(message = "El tipo es obligatorio")
        String type,

        @Schema(description = "Tasa efectiva anual en porcentaje", example = "24")
        @NotNull(message = "La tasa es obligatoria")
        @Positive(message = "La tasa debe ser mayor que cero")
        BigDecimal annualInterestRate,

        @Schema(example = "1000000")
        @NotNull(message = "El monto mínimo es obligatorio")
        @Positive(message = "El monto mínimo debe ser mayor que cero")
        BigDecimal minAmount,

        @Schema(example = "100000000")
        @NotNull(message = "El monto máximo es obligatorio")
        @Positive(message = "El monto máximo debe ser mayor que cero")
        BigDecimal maxAmount,

        @Schema(example = "12")
        @NotNull(message = "El plazo mínimo es obligatorio")
        @Min(value = 1, message = "El plazo mínimo debe ser de al menos {value} mes")
        @Max(value = 360, message = "El plazo no puede superar {value} meses")
        Integer minTermMonths,

        @Schema(example = "60")
        @NotNull(message = "El plazo máximo es obligatorio")
        @Min(value = 1, message = "El plazo máximo debe ser de al menos {value} mes")
        @Max(value = 360, message = "El plazo no puede superar {value} meses")
        Integer maxTermMonths,

        @Schema(description = "Tarifa de estudio en COP", example = "80000")
        @NotNull(message = "La tarifa de estudio es obligatoria")
        @PositiveOrZero(message = "La tarifa de estudio no puede ser negativa")
        BigDecimal studyFee,

        @ArraySchema(schema = @Schema(allowableValues = {"IDENTITY_DOCUMENT", "EMPLOYMENT_CERTIFICATE", "PAY_STUBS",
                "BANK_STATEMENTS", "VEHICLE_QUOTE"}), arraySchema = @Schema(example =
                "[\"IDENTITY_DOCUMENT\", \"EMPLOYMENT_CERTIFICATE\"]"))
        @NotEmpty(message = "El producto debe exigir al menos un requisito")
        Set<String> requiredRequirements) {
}
