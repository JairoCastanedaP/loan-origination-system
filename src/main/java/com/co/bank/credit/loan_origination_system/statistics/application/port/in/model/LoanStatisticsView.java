package com.co.bank.credit.loan_origination_system.statistics.application.port.in.model;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Estadísticas de las solicitudes (RF-22).
 *
 * @param byStatus             cantidad de solicitudes por estado
 * @param byProduct            cantidad de solicitudes por nombre de producto
 * @param approvalRate         aprobadas / decididas, entre 0 y 1 (null si no hay decisiones)
 * @param averageRequestedAmount monto promedio solicitado (null si no hay solicitudes)
 * @param averageResponseHours horas promedio entre la creación y la decisión (null si no hay decisiones)
 * @param rejectionReasons     cantidad de negaciones por motivo
 */
public record LoanStatisticsView(
        long totalApplications,
        Map<String, Long> byStatus,
        Map<String, Long> byProduct,
        long decided,
        long approved,
        long rejected,
        BigDecimal approvalRate,
        BigDecimal averageRequestedAmount,
        BigDecimal averageResponseHours,
        Map<String, Long> rejectionReasons) {
}
