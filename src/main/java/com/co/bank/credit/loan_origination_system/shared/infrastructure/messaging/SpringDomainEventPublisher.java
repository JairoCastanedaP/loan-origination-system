package com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;
import com.co.bank.credit.loan_origination_system.shared.domain.kernel.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publica los eventos de dominio como eventos de Spring. Los adaptadores de entrada los reciben con
 * {@code @EventListener}, por ejemplo el seguimiento de estados (RF-19). En la fase 07 un listener
 * adicional los enviará a Kafka.
 */
@Component
public class SpringDomainEventPublisher implements PublishDomainEventsPort {

    private static final Logger log = LoggerFactory.getLogger(SpringDomainEventPublisher.class);

    private final ApplicationEventPublisher eventPublisher;

    public SpringDomainEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void publish(DomainEvent event) {
        log.info("Domain event {} {}: {}", event.eventType(), event.version(), event);
        eventPublisher.publishEvent(event);
    }
}
