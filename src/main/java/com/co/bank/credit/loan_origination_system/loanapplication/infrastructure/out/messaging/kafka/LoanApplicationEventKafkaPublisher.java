package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.messaging.kafka;

import com.co.bank.credit.loan_origination_system.shared.domain.kernel.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Adaptador de salida hacia Kafka, como en la clase 09 del curso: escucha los eventos de dominio
 * publicados como eventos de Spring y envía los de la solicitud al tópico
 * {@code app.kafka.topics.loan-application-events}, con el id de la solicitud como clave (así los
 * eventos de una misma solicitud conservan su orden).
 * <p>
 * Si Kafka no está disponible, el error se registra en el log y la operación de negocio no se afecta.
 */
@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class LoanApplicationEventKafkaPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoanApplicationEventKafkaPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final String topic;

    public LoanApplicationEventKafkaPublisher(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper,
                                              @Value("${app.kafka.topics.loan-application-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.topic = topic;
    }

    @EventListener
    public void on(DomainEvent event) {
        LoanApplicationEventMessageMapper.toMessage(event).ifPresent(this::send);
    }

    private void send(LoanApplicationEventMessage message) {
        try {
            String json = jsonMapper.writeValueAsString(message);
            kafkaTemplate.send(topic, message.loanApplicationId().toString(), json)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.warn("Kafka: no se pudo publicar {} de {}: {}", message.eventType(),
                                    message.applicationNumber(), error.getMessage());
                        } else {
                            log.info("Kafka: publicado {} de {} en {}", message.eventType(),
                                    message.applicationNumber(), topic);
                        }
                    });
        } catch (RuntimeException e) {
            log.warn("Kafka: no se pudo publicar {} de {}: {}", message.eventType(), message.applicationNumber(),
                    e.getMessage());
        }
    }
}
