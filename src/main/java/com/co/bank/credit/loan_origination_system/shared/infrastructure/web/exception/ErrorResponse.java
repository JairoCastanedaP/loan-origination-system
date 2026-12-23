package com.co.bank.credit.loan_origination_system.shared.infrastructure.web.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

@Schema(name = "ErrorResponse", description = "Respuesta estándar de error")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        @Schema(description = "Fecha del error", example = "2026-12-02T20:15:00Z")
        Instant timestamp,
        @Schema(description = "Código HTTP", example = "422")
        int status,
        @Schema(description = "Descripción del código HTTP", example = "Unprocessable Content")
        String error,
        @Schema(description = "Código de la regla de negocio incumplida", example = "RN-12")
        String code,
        @Schema(description = "Detalle del error",
                example = "Customer ... already has an open application for product Libre inversión")
        String message,
        @Schema(description = "Ruta de la petición", example = "/api/v1/loan-applications")
        String path,
        @Schema(description = "Errores por campo (solo en errores de validación)")
        Map<String, String> fieldErrors,
        @Schema(description = "Identificador de la traza: con él se encuentran en Grafana la traza y los logs del error",
                example = "4bf92f3577b34da6a3ce929d0e0e4736")
        String traceId) {
}
