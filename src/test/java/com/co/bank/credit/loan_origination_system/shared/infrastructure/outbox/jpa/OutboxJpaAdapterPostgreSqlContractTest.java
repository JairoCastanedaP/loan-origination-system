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
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Contrato del outbox contra el adaptador JPA (el bean, con sus transacciones) en un postgres real (Testcontainers, requiere Docker).
 */
@DataJpaTest
@Import(OutboxJpaAdapter.class)
@ActiveProfiles("postgres")
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OutboxJpaAdapterPostgreSqlContractTest extends OutboxPortContractTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer database = new PostgreSQLContainer("postgres:16-alpine");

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
