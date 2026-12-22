package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ObserveLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ObserveLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditPolicy;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.util.Objects;

public class ObserveLoanApplicationService extends LoanApplicationActionService implements ObserveLoanApplicationUseCase {

    private final CreditPolicy policy;

    public ObserveLoanApplicationService(LoanApplicationCommandPort loanApplicationCommandPort,
                                         PublishDomainEventsPort publishDomainEventsPort, Clock clock, CreditPolicy policy) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
        this.policy = Objects.requireNonNull(policy, "policy cannot be null");
    }

    @Override
    public void observe(ObserveLoanApplicationCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        application.observe(command.description(), policy, now());
        saveAndPublish(application);
    }
}
