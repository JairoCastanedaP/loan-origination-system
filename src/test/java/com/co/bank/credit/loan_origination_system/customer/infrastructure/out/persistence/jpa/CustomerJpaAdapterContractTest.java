package com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerCommandPort;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerQueryPort;
import com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence.CustomerPersistenceContractTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Contrato de persistencia de clientes contra el adaptador JPA, con un PostgreSQL real levantado por
 * Testcontainers (requiere Docker).
 */
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CustomerJpaAdapterContractTest extends CustomerPersistenceContractTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private CustomerJpaRepository repository;

    @Override
    @SuppressWarnings("unchecked")
    protected <T extends CustomerCommandPort & CustomerQueryPort> T adapter() {
        return (T) new CustomerJpaAdapter(repository);
    }
}
