package com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.customer.application.port.in.model.CustomerView;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerCommandPort;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerQueryPort;
import com.co.bank.credit.loan_origination_system.customer.domain.Customer;
import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador en memoria (perfil {@code memory}), para ejecutar sin base de datos. En el perfil
 * {@code postgres} o {@code mysql} se usa el adaptador JPA.
 */
@Component
@Profile("memory")
public class InMemoryCustomerAdapter implements CustomerCommandPort, CustomerQueryPort {

    private final Map<CustomerId, Customer> customers = new ConcurrentHashMap<>();

    @Override
    public Optional<Customer> findById(CustomerId id) {
        return Optional.ofNullable(customers.get(id));
    }

    @Override
    public boolean existsByDocument(DocumentNumber document) {
        return customers.values().stream().anyMatch(c -> c.getDocument().equals(document));
    }

    @Override
    public void save(Customer customer) {
        customers.put(customer.getId(), customer);
    }

    @Override
    public Optional<CustomerView> findViewById(CustomerId id) {
        return findById(id).map(CustomerView::from);
    }

    @Override
    public Optional<CustomerView> findViewByDocument(DocumentNumber document) {
        return customers.values().stream()
                .filter(c -> c.getDocument().equals(document))
                .findFirst()
                .map(CustomerView::from);
    }
}
