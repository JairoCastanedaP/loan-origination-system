package com.co.bank.credit.loan_origination_system.notification.infrastructure.in.messaging;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.RegisterNotificationUseCase;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.command.RegisterNotificationCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;

/**
 * Adaptador de entrada desde RabbitMQ: el mismo papel que {@link LoanApplicationEventsKafkaConsumer}, con
 * el mismo caso de uso {@link RegisterNotificationUseCase}. Cambiar de broker no toca la aplicación.
 * <ul>
 *   <li>Idempotente por {@code eventId}: el outbox entrega "al menos una vez".</li>
 *   <li>Errores: Spring reintenta 3 veces y luego RabbitMQ manda el mensaje a la cola {@code .dlq}
 *   (dead letter), ver {@code RabbitMqConfig}.</li>
 * </ul>
 */
@Component
@ConditionalOnProperty(name = "app.messaging.broker", havingValue = "rabbitmq")
public class LoanApplicationEventsRabbitConsumer {

    private static final Logger log = LoggerFactory.getLogger(LoanApplicationEventsRabbitConsumer.class);

    private final RegisterNotificationUseCase registerNotificationUseCase;
    private final JsonMapper jsonMapper;

    public LoanApplicationEventsRabbitConsumer(RegisterNotificationUseCase registerNotificationUseCase,
                                               JsonMapper jsonMapper) {
        this.registerNotificationUseCase = registerNotificationUseCase;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "${app.messaging.rabbitmq.notifications-queue}")
    public void on(Message message) {
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);
        RegisterNotificationCommand command = LoanApplicationEventPayloadParser.toCommand(payload, jsonMapper);
        boolean sent = registerNotificationUseCase.register(command);
        log.debug("Evento {} {} -> notificación enviada: {}", command.eventType(), command.eventId(), sent);
    }
}
