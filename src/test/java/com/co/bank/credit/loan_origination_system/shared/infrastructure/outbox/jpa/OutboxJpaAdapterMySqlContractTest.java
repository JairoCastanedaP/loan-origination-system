package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox.jpa;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox.OutboxPortContractTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

/**
 * Contrato del outbox contra el adaptador JPA (el bean, con sus transacciones) en un mysql real (Testcontainers, requiere Docker).
 */
@DataJpaTest
@Import(OutboxJpaAdapter.class)
@ActiveProfiles("mysql")
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OutboxJpaAdapterMySqlContractTest extends OutboxPortContractTest {

    @Container
    @ServiceConnection
    static MySQLContainer database = new MySQLContainer("mysql:8.4");

    /** El adaptador como bean de Spring: con su proxy transaccional, igual que en la aplicación. */
    @Autowired
    private OutboxJpaAdapter adapter;

    @Autowired
    private OutboxMessageJpaRepository repository;

    @Override
    protected OutboxPort outbox() {
        return adapter;
    }

    @Override
    protected void reset() {
        repository.deleteAllInBatch();
    }
}
