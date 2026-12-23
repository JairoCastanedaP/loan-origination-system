package com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging.rabbitmq;

import com.co.bank.credit.loan_origination_system.shared.application.exception.MessagePublicationException;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.TraceContextPropagation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Publica los mensajes del outbox en RabbitMQ: el destino es un exchange de tipo topic y la routing key es
 * el tipo de evento ({@code loan-application.approved}), así cada consumidor se suscribe solo a lo que le
 * interesa. Usa publisher confirms: el mensaje cuenta como publicado cuando RabbitMQ confirma que lo
 * recibió y lo pudo enrutar a una cola (persistente).
 */
@Component
@ConditionalOnProperty(name = "app.messaging.broker", havingValue = "rabbitmq")
public class RabbitMessageBrokerAdapter implements MessageBrokerPort {

    private static final long CONFIRM_TIMEOUT_SECONDS = 10;

    private final RabbitTemplate rabbitTemplate;
    private final TraceContextPropagation traces;

    public RabbitMessageBrokerAdapter(RabbitTemplate rabbitTemplate, TraceContextPropagation traces) {
        this.rabbitTemplate = rabbitTemplate;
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
        Message amqpMessage = MessageBuilder.withBody(message.payload().getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding(StandardCharsets.UTF_8.name())
                .setMessageId(message.id().toString())
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .setHeader("eventType", message.eventType())
                .setHeader("messageKey", message.messageKey())
                .build();
        CorrelationData correlation = new CorrelationData(message.id().toString());
        try {
            rabbitTemplate.send(message.destination(), message.eventType(), amqpMessage, correlation);
            CorrelationData.Confirm confirm = correlation.getFuture().get(CONFIRM_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!confirm.ack()) {
                throw new MessagePublicationException("RabbitMQ rejected " + message.eventType() + ": "
                        + confirm.reason(), null);
            }
            if (correlation.getReturned() != null) {
                throw new MessagePublicationException("RabbitMQ could not route " + message.eventType()
                        + " to any queue", null);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MessagePublicationException("RabbitMQ publication interrupted", e);
        } catch (ExecutionException | TimeoutException | org.springframework.amqp.AmqpException e) {
            throw new MessagePublicationException("RabbitMQ did not confirm " + message.eventType(), e);
        }
    }

    @Override
    public String name() {
        return "rabbitmq";
    }
}
