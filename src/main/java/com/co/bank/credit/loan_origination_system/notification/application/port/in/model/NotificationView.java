package com.co.bank.credit.loan_origination_system.notification.application.port.in.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Notificación enviada al cliente por un evento de su solicitud (RF-20).
 */
public record NotificationView(UUID eventId, UUID loanApplicationId, String applicationNumber, String eventType,
                               String message, Instant occurredOn, Instant sentAt) {
}
