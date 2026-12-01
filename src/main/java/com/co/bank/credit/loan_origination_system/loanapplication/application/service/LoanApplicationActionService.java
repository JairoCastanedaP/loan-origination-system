package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.LoanApplicationNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Base de los casos de uso que modifican una solicitud existente. Todos siguen el mismo flujo:
 * cargar el agregado, ejecutar la acción del dominio, guardar y publicar los eventos.
 */
abstract class LoanApplicationActionService {

    private final LoanApplicationCommandPort loanApplicationCommandPort;
    private final PublishDomainEventsPort publishDomainEventsPort;
    private final Clock clock;

    protected LoanApplicationActionService(LoanApplicationCommandPort loanApplicationCommandPort,
                                           PublishDomainEventsPort publishDomainEventsPort, Clock clock) {
        this.loanApplicationCommandPort = Objects.requireNonNull(loanApplicationCommandPort,
                "loanApplicationCommandPort cannot be null");
        this.publishDomainEventsPort = Objects.requireNonNull(publishDomainEventsPort,
                "publishDomainEventsPort cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    protected LoanApplication load(UUID loanApplicationId) {
        LoanApplicationId id = LoanApplicationId.of(loanApplicationId);
        return loanApplicationCommandPort.findById(id)
                .orElseThrow(() -> new LoanApplicationNotFoundException(id));
    }

    protected void saveAndPublish(LoanApplication application) {
        loanApplicationCommandPort.save(application);
        publishDomainEventsPort.publishAll(application.pullDomainEvents());
    }

    protected Instant now() {
        return clock.instant();
    }
}
