package com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.rabbitmq.health.RabbitHealthIndicator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topología de RabbitMQ, declarada como código (RabbitAdmin la crea al conectarse):
 * <pre>
 *   exchange topic "loan-application-events"
 *      └─ routing key "loan-application.#" ─→ cola "loan-origination.notifications"
 *                                                 └─ (tras 3 intentos) dead letter ─→ "….notifications.dlq"
 * </pre>
 * Equivale al tópico de Kafka con su DLT. Solo se activa con {@code app.messaging.broker=rabbitmq}.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "app.messaging.broker", havingValue = "rabbitmq")
public class RabbitMqConfig {

    @Bean
    TopicExchange loanApplicationEventsExchange(
            @Value("${app.messaging.destinations.loan-application-events}") String name) {
        return ExchangeBuilder.topicExchange(name).durable(true).build();
    }

    @Bean
    DirectExchange loanApplicationEventsDeadLetterExchange(
            @Value("${app.messaging.destinations.loan-application-events}") String name) {
        return ExchangeBuilder.directExchange(name + ".dlx").durable(true).build();
    }

    @Bean
    Queue notificationsQueue(@Value("${app.messaging.rabbitmq.notifications-queue}") String queue,
                             @Value("${app.messaging.destinations.loan-application-events}") String exchange) {
        return QueueBuilder.durable(queue)
                .deadLetterExchange(exchange + ".dlx")
                .deadLetterRoutingKey(queue)
                .build();
    }

    @Bean
    Queue notificationsDeadLetterQueue(@Value("${app.messaging.rabbitmq.notifications-queue}") String queue) {
        return QueueBuilder.durable(queue + ".dlq").build();
    }

    @Bean
    Binding notificationsBinding(Queue notificationsQueue, TopicExchange loanApplicationEventsExchange) {
        return BindingBuilder.bind(notificationsQueue).to(loanApplicationEventsExchange).with("loan-application.#");
    }

    @Bean
    Binding notificationsDeadLetterBinding(Queue notificationsDeadLetterQueue,
                                           DirectExchange loanApplicationEventsDeadLetterExchange,
                                           @Value("${app.messaging.rabbitmq.notifications-queue}") String queue) {
        return BindingBuilder.bind(notificationsDeadLetterQueue).to(loanApplicationEventsDeadLetterExchange)
                .with(queue);
    }

    /**
     * Estado de RabbitMQ en /actuator/health solo cuando es el broker elegido (el indicador automático de
     * Spring Boot está apagado en application.properties, para que con Kafka no aparezca caído).
     */
    @Bean
    HealthIndicator rabbitHealthIndicator(RabbitTemplate rabbitTemplate) {
        return new RabbitHealthIndicator(rabbitTemplate);
    }
}
