package com.co.bank.credit.loan_origination_system.notification.application.port.in;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.model.NotificationView;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.query.FindNotificationsQuery;

import java.util.List;

/**
 * Consultar las notificaciones enviadas por una solicitud.
 */
@FunctionalInterface
public interface FindNotificationsUseCase {

    List<NotificationView> findByLoanApplication(FindNotificationsQuery query);
}
