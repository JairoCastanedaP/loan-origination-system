package com.co.bank.credit.loan_origination_system.notification.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.model.NotificationView;
import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationRepositoryPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registro de notificaciones en memoria (perfil {@code memory}).
 */
@Component
@Profile("memory")
public class InMemoryNotificationAdapter implements NotificationRepositoryPort {

    private final Map<UUID, NotificationView> byEventId = new ConcurrentHashMap<>();

    @Override
    public boolean existsByEventId(UUID eventId) {
        return byEventId.containsKey(eventId);
    }

    @Override
    public void save(NotificationView notification) {
        byEventId.putIfAbsent(notification.eventId(), notification);
    }

    @Override
    public List<NotificationView> findByLoanApplication(UUID loanApplicationId) {
        return byEventId.values().stream()
                .filter(n -> n.loanApplicationId().equals(loanApplicationId))
                .sorted(Comparator.comparing(NotificationView::occurredOn))
                .toList();
    }
}
