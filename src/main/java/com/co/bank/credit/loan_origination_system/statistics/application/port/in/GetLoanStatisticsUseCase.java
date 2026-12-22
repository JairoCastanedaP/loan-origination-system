package com.co.bank.credit.loan_origination_system.statistics.application.port.in;

import com.co.bank.credit.loan_origination_system.statistics.application.port.in.model.LoanStatisticsView;

/**
 * RF-22: solicitudes por estado y producto, tasa de aprobación, monto promedio, tiempo promedio de
 * respuesta y motivos de rechazo.
 */
@FunctionalInterface
public interface GetLoanStatisticsUseCase {

    LoanStatisticsView getStatistics();
}
