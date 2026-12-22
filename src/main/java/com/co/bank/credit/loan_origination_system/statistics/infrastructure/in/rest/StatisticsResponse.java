package com.co.bank.credit.loan_origination_system.statistics.infrastructure.in.rest;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.Map;

@Schema(name = "StatisticsResponse", description = "Estadísticas de las solicitudes (RF-22)")
public record StatisticsResponse(
        @Schema(example = "12") long totalApplications,
        @Schema(example = "{\"APPROVED\": 3, \"UNDER_REVIEW\": 2}") Map<String, Long> byStatus,
        @Schema(example = "{\"Libre inversión\": 8, \"Vehículo\": 4}") Map<String, Long> byProduct,
        @Schema(description = "Solicitudes con decisión", example = "5") long decided,
        @Schema(example = "4") long approved,
        @Schema(example = "1") long rejected,
        @Schema(description = "Aprobadas / decididas", example = "0.8000") BigDecimal approvalRate,
        @Schema(example = "18500000.00") BigDecimal averageRequestedAmount,
        @Schema(description = "Horas promedio entre la creación y la decisión", example = "26.50")
        BigDecimal averageResponseHours,
        @Schema(example = "{\"Inconsistencias en el certificado\": 1}") Map<String, Long> rejectionReasons) {
}
