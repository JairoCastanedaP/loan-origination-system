package com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging;

import com.co.bank.credit.loan_origination_system.shared.application.exception.MessagePublicationException;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Contract test del puerto del broker: la misma suite contra Kafka y RabbitMQ reales (Testcontainers).
 * Publicar debe dejar el mensaje en el broker con su contenido, su id y su tipo; si el broker no lo
 * confirma, el adaptador lanza {@link MessagePublicationException} para que el outbox lo reintente.
 */
public abstract class MessageBrokerPortContractTest {

    protected static final String DESTINATION = "loan-application-events";

    protected abstract MessageBrokerPort broker();

    /** Un broker configurado para no poder entregar (sin conexión o sin destino). */
    protected abstract MessageBrokerPort unreachableBroker();

    /** Lee el siguiente mensaje que llegó al destino. */
    protected abstract ReceivedMessage receive();

    protected record ReceivedMessage(String payload, String eventId, String eventType) {
    }

    protected static OutboxMessage message(String eventType) {
        UUID id = UUID.randomUUID();
        return OutboxMessage.pending(id, DESTINATION, UUID.randomUUID().toString(), eventType,
                "{\"eventId\":\"" + id + "\",\"eventType\":\"" + eventType + "\"}", null,
                Instant.parse("2026-12-23T15:00:00Z"));
    }

    @Test
    void aPublishedMessageReachesTheBrokerWithItsIdAndType() {
        OutboxMessage message = message("loan-application.approved");

        broker().publish(message);

        ReceivedMessage received = receive();
        assertThat(received.payload()).isEqualTo(message.payload());
        assertThat(received.eventId()).isEqualTo(message.id().toString());
        assertThat(received.eventType()).isEqualTo("loan-application.approved");
    }

    @Test
    void whenTheBrokerCannotDeliverThePublicationFails() {
        assertThatThrownBy(() -> unreachableBroker().publish(message("loan-application.submitted")))
                .isInstanceOf(MessagePublicationException.class);
    }
}
