package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox;

import com.co.bank.credit.loan_origination_system.shared.application.port.in.EnqueueOutboxMessageUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.PurgeOutboxMessagesUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.RelayOutboxMessagesUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;
import com.co.bank.credit.loan_origination_system.shared.application.service.EnqueueOutboxMessageService;
import com.co.bank.credit.loan_origination_system.shared.application.service.PurgeOutboxMessagesService;
import com.co.bank.credit.loan_origination_system.shared.application.service.RelayOutboxMessagesService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Casos de uso del outbox. Con {@code app.messaging.broker=none} (perfil memory, pruebas) no hay broker y
 * los eventos no se encolan.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnExpression("'${app.messaging.broker:kafka}' != 'none'")
public class OutboxConfig {

    @Bean
    EnqueueOutboxMessageUseCase enqueueOutboxMessageUseCase(OutboxPort outboxPort) {
        return new EnqueueOutboxMessageService(outboxPort);
    }

    @Bean
    RelayOutboxMessagesUseCase relayOutboxMessagesUseCase(OutboxPort outboxPort, MessageBrokerPort messageBrokerPort,
                                                          Clock clock) {
        return new RelayOutboxMessagesService(outboxPort, messageBrokerPort, clock);
    }

    @Bean
    PurgeOutboxMessagesUseCase purgeOutboxMessagesUseCase(OutboxPort outboxPort, Clock clock) {
        return new PurgeOutboxMessagesService(outboxPort, clock);
    }
}
