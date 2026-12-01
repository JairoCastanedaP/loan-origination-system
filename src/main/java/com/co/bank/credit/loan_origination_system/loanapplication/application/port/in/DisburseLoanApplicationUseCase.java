package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.DisburseLoanApplicationCommand;

/**
 * RF-17: registrar el desembolso de una solicitud aprobada.
 */
@FunctionalInterface
public interface DisburseLoanApplicationUseCase {

    void disburse(DisburseLoanApplicationCommand command);
}
