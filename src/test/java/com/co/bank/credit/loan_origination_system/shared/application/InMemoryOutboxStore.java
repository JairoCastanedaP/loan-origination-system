package com.co.bank.credit.loan_origination_system.shared.application;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox.InMemoryOutboxAdapter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Fake del outbox para las pruebas de los servicios: delega en el adaptador en memoria. */
public class InMemoryOutboxStore implements OutboxPort {

    private final InMemoryOutboxAdapter delegate = new InMemoryOutboxAdapter();

    @Override public void save(OutboxMessage message) { delegate.save(message); }
    @Override public List<OutboxMessage> findPending(int limit) { return delegate.findPending(limit); }
    @Override public void markPublished(UUID id, Instant publishedAt) { delegate.markPublished(id, publishedAt); }
    @Override public void markFailed(UUID id, String error) { delegate.markFailed(id, error); }
    @Override public long countPending() { return delegate.countPending(); }
    @Override public int deletePublishedBefore(Instant before) { return delegate.deletePublishedBefore(before); }
}
