package com.co.bank.credit.loan_origination_system.notification.application.service;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.RegisterNotificationUseCase;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.command.RegisterNotificationCommand;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.model.NotificationView;
import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationRepositoryPort;
import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationSenderPort;

import java.time.Clock;
import java.util.Map;
import java.util.Objects;

public class RegisterNotificationService implements RegisterNotificationUseCase {

    /** Eventos que se notifican al cliente y el texto de cada uno. */
    private static final Map<String, String> MESSAGES = Map.of(
            "loan-application.submitted", "Recibimos tu solicitud",
            "loan-application.observed", "Tu solicitud tiene observaciones por subsanar",
            "loan-application.approved", "Tu crédito fue aprobado",
            "loan-application.rejected", "Tu solicitud fue negada",
            "loan-application.disbursed", "Tu crédito fue desembolsado",
            "loan-application.expired", "Tu solicitud venció por no subsanar a tiempo");

    private final NotificationRepositoryPort notificationRepositoryPort;
    private final NotificationSenderPort notificationSenderPort;
    private final Clock clock;

    public RegisterNotificationService(NotificationRepositoryPort notificationRepositoryPort,
                                       NotificationSenderPort notificationSenderPort, Clock clock) {
        this.notificationRepositoryPort = Objects.requireNonNull(notificationRepositoryPort,
                "notificationRepositoryPort cannot be null");
        this.notificationSenderPort = Objects.requireNonNull(notificationSenderPort,
                "notificationSenderPort cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public boolean register(RegisterNotificationCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        String message = MESSAGES.get(command.eventType());
        if (message == null || notificationRepositoryPort.existsByEventId(command.eventId())) {
            return false;
        }
        notificationSenderPort.send(command.applicationNumber(), message);
        notificationRepositoryPort.save(new NotificationView(command.eventId(), command.loanApplicationId(),
                command.applicationNumber(), command.eventType(), message, command.occurredOn(), clock.instant()));
        return true;
    }
}
