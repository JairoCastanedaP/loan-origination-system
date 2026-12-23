package com.co.bank.credit.loan_origination_system.notification.infrastructure.in.messaging;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.command.RegisterNotificationCommand;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

/**
 * Lee el mensaje de integración de la solicitud (el mismo JSON llega por Kafka o por RabbitMQ) y lo
 * convierte en el comando del caso de uso. Un mensaje inválido lanza una excepción: el broker lo reintenta y
 * después lo deja en la cola o tópico de mensajes fallidos.
 */
final class LoanApplicationEventPayloadParser {

    private LoanApplicationEventPayloadParser() {
    }

    static RegisterNotificationCommand toCommand(String payload, JsonMapper jsonMapper) {
        JsonNode message = jsonMapper.readTree(payload);
        return new RegisterNotificationCommand(
                UUID.fromString(message.path("eventId").asString()),
                message.path("eventType").asString(),
                UUID.fromString(message.path("loanApplicationId").asString()),
                message.path("applicationNumber").asString(),
                Instant.parse(message.path("occurredOn").asString()));
    }
}
