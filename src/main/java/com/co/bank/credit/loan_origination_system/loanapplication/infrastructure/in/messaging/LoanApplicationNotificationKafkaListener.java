package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

/**
 * Adaptador de entrada desde Kafka: consume los eventos de la solicitud y genera la notificación
 * al cliente (RF-20). Por ahora la notificación se registra en el log; un envío real por correo o
 * SMS sería otro adaptador de salida.
 */
@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class LoanApplicationNotificationKafkaListener {

    private static final Logger log = LoggerFactory.getLogger(LoanApplicationNotificationKafkaListener.class);

    /** Eventos que se notifican al cliente y el texto de cada uno. */
    private static final Map<String, String> NOTIFICATIONS = Map.of(
            "loan-application.submitted", "Recibimos tu solicitud",
            "loan-application.observed", "Tu solicitud tiene observaciones por subsanar",
            "loan-application.approved", "Tu crédito fue aprobado",
            "loan-application.rejected", "Tu solicitud fue negada",
            "loan-application.disbursed", "Tu crédito fue desembolsado",
            "loan-application.expired", "Tu solicitud venció por no subsanar a tiempo");

    private final JsonMapper jsonMapper;

    public LoanApplicationNotificationKafkaListener(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "${app.kafka.topics.loan-application-events}")
    public void on(String payload) {
        JsonNode message = jsonMapper.readTree(payload);
        String text = NOTIFICATIONS.get(message.path("eventType").asString());
        if (text != null) {
            log.info("Notificación al cliente [{}]: {}", message.path("applicationNumber").asString(), text);
        }
    }
}
