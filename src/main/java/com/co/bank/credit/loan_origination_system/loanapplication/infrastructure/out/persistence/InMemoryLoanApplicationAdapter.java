package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductId;
import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.ApplicationNumberGeneratorPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationQueryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.ApplicationNumber;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationStatus;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador en memoria (perfil {@code memory}), para ejecutar sin base de datos. En el perfil
 * {@code postgres} o {@code mysql} se usa el adaptador JPA.
 * El consecutivo por año pasará a una secuencia de la base de datos.
 */
@Component
@Profile("memory")
public class InMemoryLoanApplicationAdapter
        implements LoanApplicationCommandPort, LoanApplicationQueryPort, ApplicationNumberGeneratorPort {

    private final Map<LoanApplicationId, LoanApplication> applications = new ConcurrentHashMap<>();
    private final Map<Integer, Integer> sequences = new ConcurrentHashMap<>();

    @Override
    public Optional<LoanApplication> findById(LoanApplicationId id) {
        return Optional.ofNullable(applications.get(id));
    }

    @Override
    public boolean existsOpenApplication(CustomerId customerId, CreditProductId productId) {
        return applications.values().stream().anyMatch(a -> a.getCustomerId().equals(customerId)
                && a.getProductId().equals(productId)
                && !a.getStatus().isTerminal());
    }

    @Override
    public List<LoanApplication> findAllByStatus(LoanApplicationStatus status) {
        return applications.values().stream().filter(a -> a.getStatus() == status).toList();
    }

    @Override
    public void save(LoanApplication application) {
        applications.put(application.getId(), application);
    }

    @Override
    public Optional<LoanApplicationView> findViewById(LoanApplicationId id) {
        return findById(id).map(LoanApplicationView::from);
    }

    @Override
    public List<LoanApplicationView> findAllViews() {
        return applications.values().stream().map(LoanApplicationView::from).toList();
    }

    @Override
    public synchronized ApplicationNumber next(int year) {
        return ApplicationNumber.of(year, sequences.merge(year, 1, Integer::sum));
    }
}
