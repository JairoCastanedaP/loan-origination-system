package com.co.bank.credit.loan_origination_system.shared.application.service;

import com.co.bank.credit.loan_origination_system.shared.application.port.in.PurgeOutboxMessagesUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;

import java.time.Clock;
import java.time.Duration;
import java.util.Objects;

public class PurgeOutboxMessagesService implements PurgeOutboxMessagesUseCase {

    private final OutboxPort outboxPort;
    private final Clock clock;

    public PurgeOutboxMessagesService(OutboxPort outboxPort, Clock clock) {
        this.outboxPort = Objects.requireNonNull(outboxPort, "outboxPort cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public int purge(Duration retention) {
        Objects.requireNonNull(retention, "retention cannot be null");
        return outboxPort.deletePublishedBefore(clock.instant().minus(retention));
    }
}
