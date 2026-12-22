package com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.customer.application.port.in.model.CustomerView;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerCommandPort;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerQueryPort;
import com.co.bank.credit.loan_origination_system.customer.domain.Customer;
import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Adaptador de persistencia de clientes con JPA: PostgreSQL o MySQL (perfiles {@code postgres} y {@code mysql}).
 */
@Component
@Profile({"postgres", "mysql"})
@Transactional
public class CustomerJpaAdapter implements CustomerCommandPort, CustomerQueryPort {

    private final CustomerJpaRepository repository;

    public CustomerJpaAdapter(CustomerJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Customer> findById(CustomerId id) {
        return repository.findById(id.getValue()).map(CustomerJpaMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByDocument(DocumentNumber document) {
        return repository.existsByDocumentTypeAndDocumentNumber(document.getType().name(), document.getNumber());
    }

    @Override
    public void save(Customer customer) {
        repository.save(CustomerJpaMapper.toEntity(customer));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CustomerView> findViewById(CustomerId id) {
        return findById(id).map(CustomerView::from);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CustomerView> findViewByDocument(DocumentNumber document) {
        return repository.findByDocumentTypeAndDocumentNumber(document.getType().name(), document.getNumber())
                .map(CustomerJpaMapper::toDomain)
                .map(CustomerView::from);
    }
}
