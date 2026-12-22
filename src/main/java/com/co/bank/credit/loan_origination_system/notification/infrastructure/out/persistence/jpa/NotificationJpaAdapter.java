package com.co.bank.credit.loan_origination_system.notification.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.model.NotificationView;
import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationRepositoryPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Registro de notificaciones con JPA: PostgreSQL o MySQL (perfiles {@code postgres} y {@code mysql}).
 */
@Component
@Profile({"postgres", "mysql"})
@Transactional
public class NotificationJpaAdapter implements NotificationRepositoryPort {

    private final NotificationJpaRepository repository;

    public NotificationJpaAdapter(NotificationJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEventId(UUID eventId) {
        return repository.existsById(eventId);
    }

    @Override
    public void save(NotificationView n) {
        NotificationJpaEntity e = new NotificationJpaEntity();
        e.eventId = n.eventId();
        e.loanApplicationId = n.loanApplicationId();
        e.applicationNumber = n.applicationNumber();
        e.eventType = n.eventType();
        e.message = n.message();
        e.occurredOn = n.occurredOn();
        e.sentAt = n.sentAt();
        repository.save(e);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationView> findByLoanApplication(UUID loanApplicationId) {
        return repository.findByLoanApplicationIdOrderByOccurredOnAsc(loanApplicationId).stream()
                .map(e -> new NotificationView(e.eventId, e.loanApplicationId, e.applicationNumber, e.eventType,
                        e.message, e.occurredOn, e.sentAt))
                .toList();
    }
}
