package com.co.bank.credit.loan_origination_system.shared.application.port.out;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Mensaje de integración guardado en la bandeja de salida (outbox), en la misma transacción que el cambio
 * de negocio que lo produjo. Un proceso aparte lo publica en el broker después del commit.
 *
 * @param id           id del evento de dominio: es también la clave de idempotencia de los consumidores
 * @param destination  nombre lógico del destino (tópico de Kafka o exchange de RabbitMQ)
 * @param messageKey   clave de partición: los mensajes con la misma clave conservan su orden
 * @param payload      el mensaje ya serializado (JSON); el outbox no conoce su estructura
 * @param traceParent  contexto de la traza que originó el evento (W3C {@code traceparent}), o {@code null}
 * @param publishedAt  cuándo se publicó; {@code null} mientras esté pendiente
 */
public record OutboxMessage(
        UUID id,
        String destination,
        String messageKey,
        String eventType,
        String payload,
        String traceParent,
        Instant occurredOn,
        int attempts,
        String lastError,
        Instant publishedAt) {

    public OutboxMessage {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(destination, "destination cannot be null");
        Objects.requireNonNull(messageKey, "messageKey cannot be null");
        Objects.requireNonNull(eventType, "eventType cannot be null");
        Objects.requireNonNull(payload, "payload cannot be null");
        Objects.requireNonNull(occurredOn, "occurredOn cannot be null");
    }

    /** Mensaje recién creado: pendiente y sin intentos. */
    public static OutboxMessage pending(UUID id, String destination, String messageKey, String eventType,
                                        String payload, String traceParent, Instant occurredOn) {
        return new OutboxMessage(id, destination, messageKey, eventType, payload, traceParent, occurredOn, 0, null,
                null);
    }

    public boolean isPublished() {
        return publishedAt != null;
    }
}
