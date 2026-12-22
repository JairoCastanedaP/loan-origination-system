package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.CancelLoanApplicationCommand;

/**
 * RF-18: el cliente cancela la solicitud antes de la decisión.
 */
@FunctionalInterface
public interface CancelLoanApplicationUseCase {

    void cancel(CancelLoanApplicationCommand command);
}
