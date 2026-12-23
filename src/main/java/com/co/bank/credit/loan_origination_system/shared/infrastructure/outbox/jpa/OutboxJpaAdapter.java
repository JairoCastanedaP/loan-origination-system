package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox.jpa;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Outbox en la misma base de datos que los agregados (PostgreSQL o MySQL). Es lo que da la garantía del
 * patrón: el mensaje y el cambio de negocio se confirman o se revierten juntos.
 */
@Component
@Profile({"postgres", "mysql"})
@Transactional
public class OutboxJpaAdapter implements OutboxPort {

    private final OutboxMessageJpaRepository repository;

    public OutboxJpaAdapter(OutboxMessageJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(OutboxMessage message) {
        repository.save(toEntity(message));
    }

    @Override
    public List<OutboxMessage> findPending(int limit) {
        return repository.findPendingForUpdate(PageRequest.of(0, limit)).stream()
                .map(OutboxJpaAdapter::toMessage)
                .toList();
    }

    @Override
    public void markPublished(UUID id, Instant publishedAt) {
        repository.findById(id).ifPresent(entity -> {
            entity.attempts++;
            entity.publishedAt = publishedAt;
            entity.lastError = null;
        });
    }

    @Override
    public void markFailed(UUID id, String error) {
        repository.findById(id).ifPresent(entity -> {
            entity.attempts++;
            entity.lastError = error;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public long countPending() {
        return repository.countByPublishedAtIsNull();
    }

    @Override
    public int deletePublishedBefore(Instant before) {
        return repository.deletePublishedBefore(before);
    }

    private static OutboxMessageJpaEntity toEntity(OutboxMessage message) {
        OutboxMessageJpaEntity entity = new OutboxMessageJpaEntity();
        entity.id = message.id();
        entity.destination = message.destination();
        entity.messageKey = message.messageKey();
        entity.eventType = message.eventType();
        entity.payload = message.payload();
        entity.traceParent = message.traceParent();
        entity.occurredOn = message.occurredOn();
        entity.attempts = message.attempts();
        entity.lastError = message.lastError();
        entity.publishedAt = message.publishedAt();
        return entity;
    }

    private static OutboxMessage toMessage(OutboxMessageJpaEntity entity) {
        return new OutboxMessage(entity.id, entity.destination, entity.messageKey, entity.eventType, entity.payload,
                entity.traceParent, entity.occurredOn, entity.attempts, entity.lastError, entity.publishedAt);
    }
}
