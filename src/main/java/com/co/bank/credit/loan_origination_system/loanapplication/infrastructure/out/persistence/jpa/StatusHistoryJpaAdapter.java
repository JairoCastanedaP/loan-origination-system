package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.StatusChangeView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.StatusHistoryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Seguimiento de estados con JPA: PostgreSQL o MySQL (perfiles {@code postgres} y {@code mysql}).
 */
@Component
@Profile({"postgres", "mysql"})
@Transactional
public class StatusHistoryJpaAdapter implements StatusHistoryPort {

    private final StatusHistoryJpaRepository repository;

    public StatusHistoryJpaAdapter(StatusHistoryJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void append(StatusChangeView change) {
        StatusHistoryJpaEntity entity = new StatusHistoryJpaEntity();
        entity.id = UUID.randomUUID();
        entity.loanApplicationId = change.loanApplicationId();
        entity.applicationNumber = change.applicationNumber();
        entity.fromStatus = change.fromStatus();
        entity.toStatus = change.toStatus();
        entity.occurredOn = change.occurredOn();
        repository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StatusChangeView> findByLoanApplication(LoanApplicationId loanApplicationId) {
        return repository.findByLoanApplicationIdOrderByOccurredOnAsc(loanApplicationId.getValue()).stream()
                .map(e -> new StatusChangeView(e.loanApplicationId, e.applicationNumber, e.fromStatus, e.toStatus,
                        e.occurredOn))
                .toList();
    }
}
