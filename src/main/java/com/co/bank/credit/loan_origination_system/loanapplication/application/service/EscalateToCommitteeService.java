package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.EscalateToCommitteeUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.EscalateToCommitteeCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditPolicy;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.util.Objects;

public class EscalateToCommitteeService extends LoanApplicationActionService implements EscalateToCommitteeUseCase {

    private final CreditPolicy policy;

    public EscalateToCommitteeService(LoanApplicationCommandPort loanApplicationCommandPort,
                                      PublishDomainEventsPort publishDomainEventsPort, Clock clock, CreditPolicy policy) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
        this.policy = Objects.requireNonNull(policy, "policy cannot be null");
    }

    @Override
    public void escalate(EscalateToCommitteeCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        application.escalateToCommittee(policy, now());
        saveAndPublish(application);
    }
}
