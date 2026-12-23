package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.messaging;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Mensaje de integración que se publica (Kafka o RabbitMQ) por cada evento de la solicitud. Es el contrato con los
 * consumidores (notificaciones, RF-20): no expone las clases del dominio.
 *
 * @param details datos propios de cada tipo de evento (monto, motivo, estados...)
 */
public record LoanApplicationEventMessage(
        UUID eventId,
        String eventType,
        String version,
        String source,
        Instant occurredOn,
        UUID loanApplicationId,
        String applicationNumber,
        Map<String, Object> details) {
}
