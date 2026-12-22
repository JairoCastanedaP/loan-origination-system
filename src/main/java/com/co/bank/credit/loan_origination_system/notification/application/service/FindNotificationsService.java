package com.co.bank.credit.loan_origination_system.notification.application.service;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.FindNotificationsUseCase;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.model.NotificationView;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.query.FindNotificationsQuery;
import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationRepositoryPort;

import java.util.List;
import java.util.Objects;

public class FindNotificationsService implements FindNotificationsUseCase {

    private final NotificationRepositoryPort notificationRepositoryPort;

    public FindNotificationsService(NotificationRepositoryPort notificationRepositoryPort) {
        this.notificationRepositoryPort = Objects.requireNonNull(notificationRepositoryPort,
                "notificationRepositoryPort cannot be null");
    }

    @Override
    public List<NotificationView> findByLoanApplication(FindNotificationsQuery query) {
        Objects.requireNonNull(query, "query cannot be null");
        return notificationRepositoryPort.findByLoanApplication(query.loanApplicationId());
    }
}
