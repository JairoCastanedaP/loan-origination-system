package com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging.kafka;

import com.co.bank.credit.loan_origination_system.shared.application.exception.MessagePublicationException;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.TraceContextPropagation;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Publica los mensajes del outbox en Kafka: el destino es el tópico y la clave de partición es el id de la
 * solicitud, así los eventos de una misma solicitud llegan en orden. Espera el acuse del broker antes de
 * dar el mensaje por publicado.
 */
@Component
@ConditionalOnProperty(name = "app.messaging.broker", havingValue = "kafka", matchIfMissing = true)
public class KafkaMessageBrokerAdapter implements MessageBrokerPort {

    private static final long ACK_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final TraceContextPropagation traces;

    public KafkaMessageBrokerAdapter(KafkaTemplate<String, String> kafkaTemplate, TraceContextPropagation traces) {
        this.kafkaTemplate = kafkaTemplate;
        this.traces = traces;
    }

    @Override
    public void publish(OutboxMessage message) {
        traces.inChildSpanOf(message.traceParent(), "outbox publish " + message.eventType(), () -> {
            send(message);
            return null;
        });
    }

    private void send(OutboxMessage message) {
        ProducerRecord<String, String> record = new ProducerRecord<>(message.destination(), message.messageKey(),
                message.payload());
        record.headers().add("eventId", message.id().toString().getBytes(StandardCharsets.UTF_8));
        record.headers().add("eventType", message.eventType().getBytes(StandardCharsets.UTF_8));
        try {
            kafkaTemplate.send(record).get(ACK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MessagePublicationException("Kafka publication interrupted", e);
        } catch (ExecutionException | TimeoutException | RuntimeException e) {
            throw new MessagePublicationException("Kafka did not acknowledge " + message.eventType(), e);
        }
    }

    @Override
    public String name() {
        return "kafka";
    }
}
