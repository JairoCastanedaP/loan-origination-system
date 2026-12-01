package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ObserveLoanApplicationCommand;

/**
 * RF-11: registrar una observación; el cliente tiene el plazo de RN-08 para subsanar.
 */
@FunctionalInterface
public interface ObserveLoanApplicationUseCase {

    void observe(ObserveLoanApplicationCommand command);
}
