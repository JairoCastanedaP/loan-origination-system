package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contract test del puerto del outbox: la misma suite contra el adaptador en memoria y contra el JPA en
 * PostgreSQL y MySQL reales (Testcontainers). Prueba también que la consulta con {@code SKIP LOCKED} es válida
 * en los dos motores.
 */
public abstract class OutboxPortContractTest {

    private static final Instant T0 = Instant.parse("2026-12-23T15:00:00Z");

    protected abstract OutboxPort outbox();

    /** Deja el almacenamiento vacío antes de cada prueba. */
    protected abstract void reset();

    @BeforeEach
    void startEmpty() {
        reset();
    }

    private OutboxMessage message(String eventType, int secondsAfterT0) {
        return OutboxMessage.pending(UUID.randomUUID(), "loan-application-events", "app-1", eventType,
                "{\"eventType\":\"" + eventType + "\",\"amount\":10000000}",
                "00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01", T0.plusSeconds(secondsAfterT0));
    }

    @Test
    void pendingMessagesComeOldestFirstWithAllTheirData() {
        OutboxMessage later = message("loan-application.approved", 2);
        OutboxMessage first = message("loan-application.submitted", 0);
        outbox().save(later);
        outbox().save(first);

        assertThat(outbox().findPending(10)).containsExactly(first, later);
        assertThat(outbox().countPending()).isEqualTo(2);
    }

    @Test
    void findPendingRespectsTheLimit() {
        for (int i = 0; i < 3; i++) {
            outbox().save(message("loan-application.status-changed", i));
        }

        assertThat(outbox().findPending(2)).hasSize(2);
    }

    @Test
    void publishedMessagesAreNoLongerPending() {
        OutboxMessage message = message("loan-application.submitted", 0);
        outbox().save(message);

        outbox().markPublished(message.id(), T0.plusSeconds(1));

        assertThat(outbox().findPending(10)).isEmpty();
        assertThat(outbox().countPending()).isZero();
    }

    @Test
    void aFailedAttemptKeepsTheMessagePendingAndRecordsTheError() {
        OutboxMessage message = message("loan-application.submitted", 0);
        outbox().save(message);

        outbox().markFailed(message.id(), "Kafka did not acknowledge");

        assertThat(outbox().findPending(10)).singleElement().satisfies(m -> {
            assertThat(m.attempts()).isEqualTo(1);
            assertThat(m.lastError()).isEqualTo("Kafka did not acknowledge");
            assertThat(m.isPublished()).isFalse();
        });
    }

    @Test
    void purgeDeletesOnlyOldPublishedMessages() {
        OutboxMessage old = message("loan-application.submitted", 0);
        OutboxMessage recent = message("loan-application.approved", 1);
        OutboxMessage pending = message("loan-application.disbursed", 2);
        outbox().save(old);
        outbox().save(recent);
        outbox().save(pending);
        outbox().markPublished(old.id(), T0.minus(10, ChronoUnit.DAYS));
        outbox().markPublished(recent.id(), T0);

        int deleted = outbox().deletePublishedBefore(T0.minus(7, ChronoUnit.DAYS));

        assertThat(deleted).isEqualTo(1);
        assertThat(outbox().findPending(10)).extracting(OutboxMessage::id).containsExactly(pending.id());
    }
}
