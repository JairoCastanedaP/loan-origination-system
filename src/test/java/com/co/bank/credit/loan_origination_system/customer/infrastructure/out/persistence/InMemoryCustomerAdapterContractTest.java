package com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerCommandPort;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerQueryPort;

/**
 * Contrato de persistencia de clientes contra la implementación en memoria.
 */
class InMemoryCustomerAdapterContractTest extends CustomerPersistenceContractTest {

    private final InMemoryCustomerAdapter adapter = new InMemoryCustomerAdapter();

    @Override
    @SuppressWarnings("unchecked")
    protected <T extends CustomerCommandPort & CustomerQueryPort> T adapter() {
        return (T) adapter;
    }
}
