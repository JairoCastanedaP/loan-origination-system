package com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;
import com.co.bank.credit.loan_origination_system.shared.domain.kernel.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adaptador temporal de {@link PublishDomainEventsPort}: registra cada evento en el log.
 * En la fase 07 lo reemplaza el publicador de RabbitMQ.
 */
@Component
public class LoggingDomainEventPublisher implements PublishDomainEventsPort {

    private static final Logger log = LoggerFactory.getLogger(LoggingDomainEventPublisher.class);

    @Override
    public void publish(DomainEvent event) {
        log.info("Domain event {} {}: {}", event.eventType(), event.version(), event);
    }
}
