package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ExpireOverdueLoanApplicationsUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationStatus;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * RF-13 / RN-08: vence las solicitudes observadas cuyo plazo de subsanación ya pasó.
 */
public class ExpireOverdueLoanApplicationsService implements ExpireOverdueLoanApplicationsUseCase {

    private final LoanApplicationCommandPort loanApplicationCommandPort;
    private final PublishDomainEventsPort publishDomainEventsPort;
    private final Clock clock;

    public ExpireOverdueLoanApplicationsService(LoanApplicationCommandPort loanApplicationCommandPort,
                                                PublishDomainEventsPort publishDomainEventsPort, Clock clock) {
        this.loanApplicationCommandPort = Objects.requireNonNull(loanApplicationCommandPort,
                "loanApplicationCommandPort cannot be null");
        this.publishDomainEventsPort = Objects.requireNonNull(publishDomainEventsPort,
                "publishDomainEventsPort cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public int expireOverdue() {
        Instant now = clock.instant();
        List<LoanApplication> overdue = loanApplicationCommandPort.findAllByStatus(LoanApplicationStatus.OBSERVED)
                .stream()
                .filter(application -> application.isRemediationOverdue(now))
                .toList();
        for (LoanApplication application : overdue) {
            application.expire(now);
            loanApplicationCommandPort.save(application);
            publishDomainEventsPort.publishAll(application.pullDomainEvents());
        }
        return overdue.size();
    }
}
