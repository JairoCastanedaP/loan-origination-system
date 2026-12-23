package com.co.bank.credit.loan_origination_system.shared.application.port.in.command;

import java.time.Instant;
import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonBlank;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

/**
 * Mensaje de integración que se agrega al outbox.
 *
 * @param traceParent contexto W3C de la traza actual; opcional
 */
public record EnqueueOutboxMessageCommand(UUID eventId, String destination, String messageKey, String eventType,
                                          String payload, String traceParent, Instant occurredOn) {

    public EnqueueOutboxMessageCommand {
        nonNull(eventId, "eventId");
        destination = nonBlank(destination, "destination");
        messageKey = nonBlank(messageKey, "messageKey");
        eventType = nonBlank(eventType, "eventType");
        payload = nonBlank(payload, "payload");
        nonNull(occurredOn, "occurredOn");
    }
}
