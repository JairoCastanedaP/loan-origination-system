package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.CancelLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.CancelLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.util.Objects;

public class CancelLoanApplicationService extends LoanApplicationActionService implements CancelLoanApplicationUseCase {

    public CancelLoanApplicationService(LoanApplicationCommandPort loanApplicationCommandPort,
                                        PublishDomainEventsPort publishDomainEventsPort, Clock clock) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
    }

    @Override
    public void cancel(CancelLoanApplicationCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        application.cancel(command.reason(), now());
        saveAndPublish(application);
    }
}
