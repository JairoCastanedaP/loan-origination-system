package com.co.bank.credit.loan_origination_system.survey.infrastructure.in.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(name = "AnswerSurveyRequest", description = "Encuesta de satisfacción de una solicitud cerrada (RF-21)")
public record AnswerSurveyRequest(
        @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        @NotNull(message = "La solicitud es obligatoria")
        UUID loanApplicationId,

        @Schema(description = "Calificación de 1 a 5 (RN-13)", example = "5")
        @NotNull(message = "La calificación es obligatoria")
        @Min(value = 1, message = "La calificación mínima es {value}")
        @Max(value = 5, message = "La calificación máxima es {value}")
        Integer rating,

        @Schema(description = "Comentario opcional", example = "El proceso fue claro y rápido")
        @Size(max = 500, message = "El comentario no debe superar {max} caracteres")
        String comment) {
}
