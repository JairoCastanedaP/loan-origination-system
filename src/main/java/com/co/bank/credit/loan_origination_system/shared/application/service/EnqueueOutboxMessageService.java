package com.co.bank.credit.loan_origination_system.shared.application.service;

import com.co.bank.credit.loan_origination_system.shared.application.port.in.EnqueueOutboxMessageUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.command.EnqueueOutboxMessageCommand;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxMessage;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;

import java.util.Objects;

public class EnqueueOutboxMessageService implements EnqueueOutboxMessageUseCase {

    private final OutboxPort outboxPort;

    public EnqueueOutboxMessageService(OutboxPort outboxPort) {
        this.outboxPort = Objects.requireNonNull(outboxPort, "outboxPort cannot be null");
    }

    @Override
    public void enqueue(EnqueueOutboxMessageCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        outboxPort.save(OutboxMessage.pending(command.eventId(), command.destination(), command.messageKey(),
                command.eventType(), command.payload(), command.traceParent(), command.occurredOn()));
    }
}
