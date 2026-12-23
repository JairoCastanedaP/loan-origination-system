package com.co.bank.credit.loan_origination_system.shared.application;

import com.co.bank.credit.loan_origination_system.shared.application.exception.InvalidCommandException;
import com.co.bank.credit.loan_origination_system.shared.application.exception.MessagePublicationException;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.command.EnqueueOutboxMessageCommand;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.model.RelayResult;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.application.service.EnqueueOutboxMessageService;
import com.co.bank.credit.loan_origination_system.shared.application.service.PurgeOutboxMessagesService;
import com.co.bank.credit.loan_origination_system.shared.application.service.RelayOutboxMessagesService;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OutboxServicesTest {

    private static final Instant T0 = Instant.parse("2026-12-23T15:00:00Z");

    private final InMemoryOutboxStore outbox = new InMemoryOutboxStore();
    private final MutableClock clock = new MutableClock(T0.plusSeconds(2), ZoneOffset.UTC);
    private final FakeBroker broker = new FakeBroker();
    private final EnqueueOutboxMessageService enqueue = new EnqueueOutboxMessageService(outbox);
    private final RelayOutboxMessagesService relay = new RelayOutboxMessagesService(outbox, broker, clock);

    /** Broker falso: guarda lo publicado y puede "caerse" o rechazar un mensaje puntual. */
    static final class FakeBroker implements MessageBrokerPort {
        final List<String> published = new ArrayList<>();
        final Set<String> rejected = new HashSet<>();
        boolean down;

        @Override
        public void publish(OutboxMessage message) {
            if (down || rejected.contains(message.eventType())) {
                throw new MessagePublicationException("broker unavailable", new IllegalStateException("down"));
            }
            published.add(message.eventType());
        }

        @Override
        public String name() {
            return "fake";
        }
    }

    private UUID enqueue(String eventType, int secondsAfterT0) {
        UUID id = UUID.randomUUID();
        enqueue.enqueue(new EnqueueOutboxMessageCommand(id, "loan-application-events", "app-1", eventType,
                "{\"eventType\":\"" + eventType + "\"}", null, T0.plusSeconds(secondsAfterT0)));
        return id;
    }

    @Test
    void publishesPendingMessagesInTheOrderTheyOccurredAndMarksThem() {
        enqueue("loan-application.approved", 1);
        enqueue("loan-application.submitted", 0);

        RelayResult result = relay.relay(10);

        assertThat(broker.published).containsExactly("loan-application.submitted", "loan-application.approved");
        assertThat(result.published()).isEqualTo(2);
        assertThat(result.lags()).containsExactly(Duration.ofSeconds(2), Duration.ofSeconds(1));
        assertThat(outbox.countPending()).isZero();
        assertThat(relay.relay(10).published()).as("ya publicados: no se reenvían").isZero();
    }

    @Test
    void whileTheBrokerIsDownMessagesWaitAndLeaveWhenItComesBack() {
        UUID id = enqueue("loan-application.submitted", 0);
        broker.down = true;

        RelayResult whileDown = relay.relay(10);

        assertThat(whileDown.failed()).isEqualTo(1);
        assertThat(outbox.countPending()).isEqualTo(1);
        assertThat(outbox.findPending(1).getFirst()).satisfies(m -> {
            assertThat(m.id()).isEqualTo(id);
            assertThat(m.attempts()).isEqualTo(1);
            assertThat(m.lastError()).contains("broker unavailable");
        });

        broker.down = false;
        assertThat(relay.relay(10).published()).isEqualTo(1);
        assertThat(outbox.countPending()).isZero();
    }

    @Test
    void aFailureStopsThePassSoLaterEventsAreNotPublishedBeforeEarlierOnes() {
        enqueue("loan-application.submitted", 0);
        enqueue("loan-application.observed", 1);
        enqueue("loan-application.approved", 2);
        broker.rejected.add("loan-application.observed");

        RelayResult result = relay.relay(10);

        assertThat(broker.published).containsExactly("loan-application.submitted");
        assertThat(result.published()).isEqualTo(1);
        assertThat(result.failed()).isEqualTo(1);
        assertThat(outbox.countPending()).isEqualTo(2);
    }

    @Test
    void respectsTheBatchSize() {
        for (int i = 0; i < 5; i++) {
            enqueue("loan-application.status-changed", i);
        }

        assertThat(relay.relay(2).published()).isEqualTo(2);
        assertThat(outbox.countPending()).isEqualTo(3);
        assertThatThrownBy(() -> relay.relay(0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void purgeDeletesOnlyPublishedMessagesOlderThanTheRetention() {
        enqueue("loan-application.submitted", 0);
        relay.relay(10);                                   // publicado en T0 + 2 s
        enqueue("loan-application.approved", 5);           // pendiente
        clock.advance(Duration.ofDays(8));

        int deleted = new PurgeOutboxMessagesService(outbox, clock).purge(Duration.ofDays(7));

        assertThat(deleted).isEqualTo(1);
        assertThat(outbox.countPending()).as("los pendientes nunca se borran").isEqualTo(1);
    }

    @Test
    void enqueueValidatesTheCommand() {
        assertThatThrownBy(() -> new EnqueueOutboxMessageCommand(UUID.randomUUID(), " ", "key", "type", "{}", null,
                T0)).isInstanceOf(InvalidCommandException.class).hasMessageContaining("destination");
    }
}
