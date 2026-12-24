package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ApproveLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ApproveLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditPolicy;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Decider;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.util.Objects;

public class ApproveLoanApplicationService extends LoanApplicationActionService implements ApproveLoanApplicationUseCase {

    private final CreditPolicy policy;

    public ApproveLoanApplicationService(LoanApplicationCommandPort loanApplicationCommandPort,
                                         PublishDomainEventsPort publishDomainEventsPort, Clock clock, CreditPolicy policy) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
        this.policy = Objects.requireNonNull(policy, "policy cannot be null");
    }

    @Override
    public void approve(ApproveLoanApplicationCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        application.approve(new Decider(command.decidedBy(), command.authorities()), command.justification(), policy, now());
        saveAndPublish(application);
    }
}
