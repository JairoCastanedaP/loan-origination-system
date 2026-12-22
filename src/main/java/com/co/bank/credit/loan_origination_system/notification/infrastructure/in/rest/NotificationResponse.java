package com.co.bank.credit.loan_origination_system.notification.infrastructure.in.rest;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(name = "NotificationResponse", description = "Notificación enviada al cliente (RF-20)")
public record NotificationResponse(
        UUID eventId,
        @Schema(example = "loan-application.approved") String eventType,
        @Schema(example = "Tu crédito fue aprobado") String message,
        Instant occurredOn,
        Instant sentAt) {
}
