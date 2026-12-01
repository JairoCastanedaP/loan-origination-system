package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.DisburseLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.DisburseLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.util.Objects;

public class DisburseLoanApplicationService extends LoanApplicationActionService implements DisburseLoanApplicationUseCase {

    public DisburseLoanApplicationService(LoanApplicationCommandPort loanApplicationCommandPort,
                                          PublishDomainEventsPort publishDomainEventsPort, Clock clock) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
    }

    @Override
    public void disburse(DisburseLoanApplicationCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        application.disburse(command.disbursedBy(), now());
        saveAndPublish(application);
    }
}
