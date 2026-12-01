package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RegisterStudyFeePaymentUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RegisterStudyFeePaymentCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;

import java.time.Clock;
import java.util.Objects;

public class RegisterStudyFeePaymentService extends LoanApplicationActionService implements RegisterStudyFeePaymentUseCase {

    public RegisterStudyFeePaymentService(LoanApplicationCommandPort loanApplicationCommandPort,
                                          PublishDomainEventsPort publishDomainEventsPort, Clock clock) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
    }

    @Override
    public void register(RegisterStudyFeePaymentCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        application.registerStudyFeePayment(Money.of(command.amount()), command.paymentReference(), now());
        saveAndPublish(application);
    }
}
