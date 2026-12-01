package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

/**
 * RF-13: vencer las solicitudes observadas que superaron el plazo de subsanación.
 * Devuelve cuántas vencieron. En la fase 07 lo ejecuta un job programado.
 */
@FunctionalInterface
public interface ExpireOverdueLoanApplicationsUseCase {

    int expireOverdue();
}
