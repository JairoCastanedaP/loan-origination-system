package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Outbox en memoria (perfil {@code memory}). Sin base de datos no hay transacción que proteger, pero el
 * flujo es el mismo y el contract test lo compara con el adaptador JPA.
 */
@Component
@Profile("memory")
public class InMemoryOutboxAdapter implements OutboxPort {

    private final Map<UUID, OutboxMessage> messages = new ConcurrentHashMap<>();

    @Override
    public void save(OutboxMessage message) {
        messages.put(message.id(), message);
    }

    @Override
    public synchronized List<OutboxMessage> findPending(int limit) {
        return messages.values().stream()
                .filter(m -> !m.isPublished())
                .sorted(Comparator.comparing(OutboxMessage::occurredOn))
                .limit(limit)
                .toList();
    }

    @Override
    public void markPublished(UUID id, Instant publishedAt) {
        messages.computeIfPresent(id, (key, m) -> new OutboxMessage(m.id(), m.destination(), m.messageKey(),
                m.eventType(), m.payload(), m.traceParent(), m.occurredOn(), m.attempts() + 1, null, publishedAt));
    }

    @Override
    public void markFailed(UUID id, String error) {
        messages.computeIfPresent(id, (key, m) -> new OutboxMessage(m.id(), m.destination(), m.messageKey(),
                m.eventType(), m.payload(), m.traceParent(), m.occurredOn(), m.attempts() + 1, error, null));
    }

    @Override
    public long countPending() {
        return messages.values().stream().filter(m -> !m.isPublished()).count();
    }

    @Override
    public int deletePublishedBefore(Instant before) {
        int before0 = messages.size();
        messages.values().removeIf(m -> m.isPublished() && m.publishedAt().isBefore(before));
        return before0 - messages.size();
    }
}
