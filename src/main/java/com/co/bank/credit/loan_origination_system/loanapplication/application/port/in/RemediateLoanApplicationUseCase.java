package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RemediateLoanApplicationCommand;

/**
 * RF-12: subsanar las observaciones dentro del plazo.
 */
@FunctionalInterface
public interface RemediateLoanApplicationUseCase {

    void remediate(RemediateLoanApplicationCommand command);
}
