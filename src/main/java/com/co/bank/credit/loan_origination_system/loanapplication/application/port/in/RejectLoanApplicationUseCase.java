package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RejectLoanApplicationCommand;

/**
 * RF-15: negar la solicitud con un motivo.
 */
@FunctionalInterface
public interface RejectLoanApplicationUseCase {

    void reject(RejectLoanApplicationCommand command);
}
