package com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging.rabbitmq.RabbitMessageBrokerAdapter;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.TraceContextPropagation;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.rabbitmq.RabbitMQContainer;

import java.nio.charset.StandardCharsets;

/**
 * Adaptador de RabbitMQ contra un broker real (Testcontainers, requiere Docker). Con publisher confirms y
 * {@code mandatory}: publicar en un exchange sin colas enlazadas también falla, porque nadie lo recibiría.
 */
@Testcontainers
class RabbitMessageBrokerAdapterContractTest extends MessageBrokerPortContractTest {

    private static final String QUEUE = "contract.notifications";

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:4.4-management-alpine");

    private static RabbitTemplate template;

    @BeforeAll
    static void declareTopology() {
        CachingConnectionFactory connections = new CachingConnectionFactory(rabbit.getHost(), rabbit.getAmqpPort());
        connections.setUsername(rabbit.getAdminUsername());
        connections.setPassword(rabbit.getAdminPassword());
        connections.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        connections.setPublisherReturns(true);
        template = new RabbitTemplate(connections);
        template.setMandatory(true);
        RabbitAdmin admin = new RabbitAdmin(connections);
        TopicExchange exchange = new TopicExchange(DESTINATION);
        Queue queue = new Queue(QUEUE);
        admin.declareExchange(exchange);
        admin.declareQueue(queue);
        admin.declareBinding(BindingBuilder.bind(queue).to(exchange).with("loan-application.#"));
        admin.declareExchange(new TopicExchange("no-queues-bound"));
    }

    private static TraceContextPropagation noTracing() {
        StaticListableBeanFactory beans = new StaticListableBeanFactory();
        return new TraceContextPropagation(beans.getBeanProvider(io.micrometer.tracing.Tracer.class),
                beans.getBeanProvider(io.micrometer.tracing.propagation.Propagator.class));
    }

    @Override
    protected MessageBrokerPort broker() {
        return new RabbitMessageBrokerAdapter(template, noTracing());
    }

    @Override
    protected MessageBrokerPort unreachableBroker() {
        // El broker está arriba, pero el exchange no tiene colas: el mensaje volvería "devuelto" (mandatory)
        RabbitMessageBrokerAdapter adapter = new RabbitMessageBrokerAdapter(template, noTracing());
        return new MessageBrokerPort() {
            @Override
            public void publish(OutboxMessage message) {
                adapter.publish(new OutboxMessage(message.id(), "no-queues-bound", message.messageKey(),
                        message.eventType(), message.payload(), null, message.occurredOn(), 0, null, null));
            }

            @Override
            public String name() {
                return adapter.name();
            }
        };
    }

    @Override
    protected ReceivedMessage receive() {
        Message message = template.receive(QUEUE, 10_000);
        return new ReceivedMessage(new String(message.getBody(), StandardCharsets.UTF_8),
                message.getMessageProperties().getMessageId(),
                message.getMessageProperties().getHeader("eventType"));
    }
}
