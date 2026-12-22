package com.co.bank.credit.loan_origination_system.notification.application.port.out;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.model.NotificationView;

import java.util.List;
import java.util.UUID;

/**
 * Registro de notificaciones enviadas. Guarda el id del evento para garantizar la idempotencia.
 */
public interface NotificationRepositoryPort {

    boolean existsByEventId(UUID eventId);

    void save(NotificationView notification);

    List<NotificationView> findByLoanApplication(UUID loanApplicationId);
}
