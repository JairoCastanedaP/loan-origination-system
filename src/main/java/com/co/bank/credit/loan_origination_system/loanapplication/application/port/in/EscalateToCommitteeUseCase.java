package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.EscalateToCommitteeCommand;

/**
 * RF-14: escalar al comité los montos que superan la atribución del analista (RN-07).
 */
@FunctionalInterface
public interface EscalateToCommitteeUseCase {

    void escalate(EscalateToCommitteeCommand command);
}
