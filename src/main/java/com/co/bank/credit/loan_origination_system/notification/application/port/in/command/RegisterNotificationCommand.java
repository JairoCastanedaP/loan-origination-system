package com.co.bank.credit.loan_origination_system.notification.application.port.in.command;

import java.time.Instant;
import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonBlank;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

/**
 * Evento recibido por mensajería. El {@code eventId} es la clave de idempotencia.
 */
public record RegisterNotificationCommand(UUID eventId, String eventType, UUID loanApplicationId,
                                          String applicationNumber, Instant occurredOn) {

    public RegisterNotificationCommand {
        nonNull(eventId, "eventId");
        eventType = nonBlank(eventType, "eventType");
        nonNull(loanApplicationId, "loanApplicationId");
        applicationNumber = nonBlank(applicationNumber, "applicationNumber");
        nonNull(occurredOn, "occurredOn");
    }
}
