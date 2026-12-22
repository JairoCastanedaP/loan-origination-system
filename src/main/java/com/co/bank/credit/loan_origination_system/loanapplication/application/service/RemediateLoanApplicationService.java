package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RemediateLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RemediateLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.util.Objects;

public class RemediateLoanApplicationService extends LoanApplicationActionService implements RemediateLoanApplicationUseCase {

    public RemediateLoanApplicationService(LoanApplicationCommandPort loanApplicationCommandPort,
                                           PublishDomainEventsPort publishDomainEventsPort, Clock clock) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
    }

    @Override
    public void remediate(RemediateLoanApplicationCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        application.remediate(now());
        saveAndPublish(application);
    }
}
