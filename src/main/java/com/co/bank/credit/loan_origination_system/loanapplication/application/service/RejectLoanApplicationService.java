package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RejectLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RejectLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditPolicy;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Decider;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.util.Objects;

public class RejectLoanApplicationService extends LoanApplicationActionService implements RejectLoanApplicationUseCase {

    private final CreditPolicy policy;

    public RejectLoanApplicationService(LoanApplicationCommandPort loanApplicationCommandPort,
                                        PublishDomainEventsPort publishDomainEventsPort, Clock clock, CreditPolicy policy) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
        this.policy = Objects.requireNonNull(policy, "policy cannot be null");
    }

    @Override
    public void reject(RejectLoanApplicationCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        application.reject(new Decider(command.decidedBy(), command.authorities()), command.reason(), policy, now());
        saveAndPublish(application);
    }
}
