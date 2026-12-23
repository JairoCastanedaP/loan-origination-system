package com.co.bank.credit.loan_origination_system.shared.application.port.out;

/**
 * Broker de mensajería donde se publican los mensajes del outbox: Kafka o RabbitMQ, según
 * {@code app.messaging.broker}. Los casos de uso no saben cuál es.
 */
public interface MessageBrokerPort {

    /**
     * Publica el mensaje y espera la confirmación del broker.
     *
     * @throws com.co.bank.credit.loan_origination_system.shared.application.exception.MessagePublicationException
     *         si el broker no confirmó la recepción; el mensaje sigue pendiente y se reintenta
     */
    void publish(OutboxMessage message);

    /** Nombre del broker, para logs y métricas. */
    String name();
}
