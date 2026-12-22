package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RecordStatusChangeCommand;

/**
 * RF-19: registra un cambio de estado en el seguimiento. Lo invoca el listener del evento
 * {@code LoanApplicationStatusChanged}.
 */
@FunctionalInterface
public interface RecordStatusChangeUseCase {

    void record(RecordStatusChangeCommand command);
}
