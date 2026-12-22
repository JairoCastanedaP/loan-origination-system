package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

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
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Adaptador de persistencia de solicitudes con JPA: PostgreSQL o MySQL (perfiles {@code postgres} y {@code mysql}).
 * También entrega el consecutivo anual del número de solicitud.
 */
@Component
@Profile({"postgres", "mysql"})
@Transactional
public class LoanApplicationJpaAdapter
        implements LoanApplicationCommandPort, LoanApplicationQueryPort, ApplicationNumberGeneratorPort {

    private static final List<String> TERMINAL_STATUSES = Arrays.stream(LoanApplicationStatus.values())
            .filter(LoanApplicationStatus::isTerminal).map(Enum::name).toList();

    private final LoanApplicationJpaRepository repository;
    private final ApplicationNumberSequenceJpaRepository sequenceRepository;

    public LoanApplicationJpaAdapter(LoanApplicationJpaRepository repository,
                                     ApplicationNumberSequenceJpaRepository sequenceRepository) {
        this.repository = repository;
        this.sequenceRepository = sequenceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoanApplication> findById(LoanApplicationId id) {
        return repository.findById(id.getValue()).map(LoanApplicationJpaMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsOpenApplication(CustomerId customerId, CreditProductId productId) {
        return repository.existsByCustomerIdAndCreditProductIdAndStatusNotIn(customerId.getValue(),
                productId.getValue(), TERMINAL_STATUSES);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanApplication> findAllByStatus(LoanApplicationStatus status) {
        return repository.findAllByStatus(status.name()).stream().map(LoanApplicationJpaMapper::toDomain).toList();
    }

    @Override
    public void save(LoanApplication application) {
        repository.save(LoanApplicationJpaMapper.toEntity(application));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LoanApplicationView> findViewById(LoanApplicationId id) {
        return findById(id).map(LoanApplicationView::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanApplicationView> findAllViews() {
        return repository.findAll().stream().map(LoanApplicationJpaMapper::toDomain)
                .map(LoanApplicationView::from).toList();
    }

    @Override
    public ApplicationNumber next(int year) {
        ApplicationNumberSequenceJpaEntity sequence = sequenceRepository.findForUpdate(year)
                .orElseGet(() -> new ApplicationNumberSequenceJpaEntity(year, 0));
        sequence.lastValue++;
        sequenceRepository.save(sequence);
        return ApplicationNumber.of(year, sequence.lastValue);
    }
}
