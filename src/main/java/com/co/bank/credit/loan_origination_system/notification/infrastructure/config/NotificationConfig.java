package com.co.bank.credit.loan_origination_system.notification.infrastructure.config;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.FindNotificationsUseCase;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.RegisterNotificationUseCase;
import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationRepositoryPort;
import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationSenderPort;
import com.co.bank.credit.loan_origination_system.notification.application.service.FindNotificationsService;
import com.co.bank.credit.loan_origination_system.notification.application.service.RegisterNotificationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class NotificationConfig {

    @Bean
    RegisterNotificationUseCase registerNotificationUseCase(NotificationRepositoryPort repository,
                                                            NotificationSenderPort sender, Clock clock) {
        return new RegisterNotificationService(repository, sender, clock);
    }

    @Bean
    FindNotificationsUseCase findNotificationsUseCase(NotificationRepositoryPort repository) {
        return new FindNotificationsService(repository);
    }
}
