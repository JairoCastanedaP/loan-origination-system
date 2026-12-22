package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ApproveLoanApplicationCommand;

/**
 * RF-15 y RF-16: aprobar la solicitud y generar el plan de pagos.
 */
@FunctionalInterface
public interface ApproveLoanApplicationUseCase {

    void approve(ApproveLoanApplicationCommand command);
}
