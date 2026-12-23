package com.co.bank.credit.loan_origination_system.notification.infrastructure.in.messaging;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.RegisterNotificationUseCase;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.command.RegisterNotificationCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;


/**
 * Adaptador de entrada desde Kafka: consume los eventos de la solicitud e invoca el caso de uso
 * {@link RegisterNotificationUseCase} (RF-20).
 * <ul>
 *   <li>Idempotente: el caso de uso descarta un {@code eventId} ya procesado, así que una reentrega del
 *   broker no duplica la notificación.</li>
 *   <li>Errores: si el mensaje no se puede procesar, la excepción sube al contenedor de Kafka, que
 *   reintenta y luego lo envía al tópico de mensajes fallidos ({@code .DLT}); ver {@code KafkaConfig}.</li>
 * </ul>
 */
@Component
@ConditionalOnProperty(name = "app.messaging.broker", havingValue = "kafka", matchIfMissing = true)
public class LoanApplicationEventsKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(LoanApplicationEventsKafkaConsumer.class);

    private final RegisterNotificationUseCase registerNotificationUseCase;
    private final JsonMapper jsonMapper;

    public LoanApplicationEventsKafkaConsumer(RegisterNotificationUseCase registerNotificationUseCase,
                                              JsonMapper jsonMapper) {
        this.registerNotificationUseCase = registerNotificationUseCase;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "${app.messaging.destinations.loan-application-events}")
    public void on(String payload) {
        RegisterNotificationCommand command = LoanApplicationEventPayloadParser.toCommand(payload, jsonMapper);
        boolean sent = registerNotificationUseCase.register(command);
        log.debug("Evento {} {} -> notificación enviada: {}", command.eventType(), command.eventId(), sent);
    }
}
