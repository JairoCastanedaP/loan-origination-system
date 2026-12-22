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
import org.testcontainers.mysql.MySQLContainer;

/**
 * El mismo contrato de persistencia de clientes y el mismo adaptador JPA que
 * {@link CustomerJpaAdapterContractTest}, ahora contra un MySQL real levantado por Testcontainers
 * (requiere Docker). Demuestra que un único adaptador JPA cumple el puerto en los dos motores: no hace
 * falta un adaptador por base de datos, porque la tecnología (JPA) es la misma.
 */
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CustomerJpaAdapterMySqlContractTest extends CustomerPersistenceContractTest {

    @Container
    @ServiceConnection
    static MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Autowired
    private CustomerJpaRepository repository;

    @Override
    @SuppressWarnings("unchecked")
    protected <T extends CustomerCommandPort & CustomerQueryPort> T adapter() {
        return (T) new CustomerJpaAdapter(repository);
    }
}
