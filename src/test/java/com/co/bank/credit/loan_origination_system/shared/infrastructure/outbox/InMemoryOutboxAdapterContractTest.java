package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;

class InMemoryOutboxAdapterContractTest extends OutboxPortContractTest {

    private InMemoryOutboxAdapter adapter;

    @Override
    protected void reset() {
        adapter = new InMemoryOutboxAdapter();
    }

    @Override
    protected OutboxPort outbox() {
        return adapter;
    }
}
