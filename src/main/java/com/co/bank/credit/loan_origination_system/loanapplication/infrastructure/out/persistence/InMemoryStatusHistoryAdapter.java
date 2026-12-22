package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.StatusChangeView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.StatusHistoryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Seguimiento de estados en memoria (perfil {@code memory}).
 */
@Component
@Profile("memory")
public class InMemoryStatusHistoryAdapter implements StatusHistoryPort {

    private final List<StatusChangeView> changes = new CopyOnWriteArrayList<>();

    @Override
    public void append(StatusChangeView change) {
        changes.add(change);
    }

    @Override
    public List<StatusChangeView> findByLoanApplication(LoanApplicationId loanApplicationId) {
        return changes.stream()
                .filter(c -> c.loanApplicationId().equals(loanApplicationId.getValue()))
                .sorted(Comparator.comparing(StatusChangeView::occurredOn))
                .toList();
    }
}
