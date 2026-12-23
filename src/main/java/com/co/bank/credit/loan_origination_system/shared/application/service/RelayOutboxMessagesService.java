package com.co.bank.credit.loan_origination_system.shared.application.service;

import com.co.bank.credit.loan_origination_system.shared.application.exception.MessagePublicationException;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.RelayOutboxMessagesUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.model.RelayResult;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RelayOutboxMessagesService implements RelayOutboxMessagesUseCase {

    private static final int MAX_ERROR_LENGTH = 500;

    private final OutboxPort outboxPort;
    private final MessageBrokerPort messageBrokerPort;
    private final Clock clock;

    public RelayOutboxMessagesService(OutboxPort outboxPort, MessageBrokerPort messageBrokerPort, Clock clock) {
        this.outboxPort = Objects.requireNonNull(outboxPort, "outboxPort cannot be null");
        this.messageBrokerPort = Objects.requireNonNull(messageBrokerPort, "messageBrokerPort cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public RelayResult relay(int batchSize) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("batchSize must be positive");
        }
        List<Duration> lags = new ArrayList<>();
        for (OutboxMessage message : outboxPort.findPending(batchSize)) {
            try {
                messageBrokerPort.publish(message);
            } catch (MessagePublicationException e) {
                outboxPort.markFailed(message.id(), truncate(e));
                // Se detiene la pasada: publicar los siguientes rompería el orden de los eventos (por ejemplo,
                // "aprobada" antes que "radicada"). Si el broker está caído, fallarían igual.
                return new RelayResult(lags, 1);
            }
            Instant now = clock.instant();
            outboxPort.markPublished(message.id(), now);
            lags.add(Duration.between(message.occurredOn(), now));
        }
        return new RelayResult(lags, 0);
    }

    private static String truncate(Exception e) {
        Throwable root = e.getCause() != null ? e.getCause() : e;
        String text = e.getMessage() + ": " + root;
        return text.length() <= MAX_ERROR_LENGTH ? text : text.substring(0, MAX_ERROR_LENGTH);
    }
}
