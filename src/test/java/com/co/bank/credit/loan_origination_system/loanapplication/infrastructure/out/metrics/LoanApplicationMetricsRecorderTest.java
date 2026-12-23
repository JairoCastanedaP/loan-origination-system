package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.metrics;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationStatus;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationApproved;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationDisbursed;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationStatusChanged;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LoanApplicationMetricsRecorderTest {

    private static final Instant NOW = Instant.parse("2026-12-23T15:00:00Z");

    private final SimpleMeterRegistry registry = new SimpleMeterRegistry();
    private final LoanApplicationMetricsRecorder recorder = new LoanApplicationMetricsRecorder(registry);

    private void transition(LoanApplicationStatus from, LoanApplicationStatus to) {
        recorder.on(new LoanApplicationStatusChanged(UUID.randomUUID(), NOW, UUID.randomUUID(), "LOS-2026-000001",
                from, to));
    }

    @Test
    void countsStatusTransitionsTaggedWithOriginAndDestination() {
        transition(LoanApplicationStatus.UNDER_REVIEW, LoanApplicationStatus.APPROVED);
        transition(LoanApplicationStatus.UNDER_REVIEW, LoanApplicationStatus.APPROVED);
        transition(LoanApplicationStatus.UNDER_REVIEW, LoanApplicationStatus.REJECTED);

        assertThat(registry.get(LoanApplicationMetricsRecorder.TRANSITIONS)
                .tags("from", "UNDER_REVIEW", "to", "APPROVED").counter().count()).isEqualTo(2);
        assertThat(registry.get(LoanApplicationMetricsRecorder.TRANSITIONS)
                .tags("from", "UNDER_REVIEW", "to", "REJECTED").counter().count()).isEqualTo(1);
    }

    @Test
    void validTransitionsStartAtZeroSoTheFirstIncrementIsNotLost() {
        assertThat(registry.get(LoanApplicationMetricsRecorder.TRANSITIONS)
                .tags("from", "UNDER_REVIEW", "to", "APPROVED").counter().count()).isZero();
        assertThat(registry.find(LoanApplicationMetricsRecorder.TRANSITIONS)
                .tags("from", "DISBURSED", "to", "DRAFT").counter())
                .as("transición que la máquina de estados no permite").isNull();
        assertThat(registry.get(LoanApplicationMetricsRecorder.DISBURSED_AMOUNT).summary().count()).isZero();
    }

    @Test
    void recordsApprovedAmountsByWhoDecided() {
        recorder.on(new LoanApplicationApproved(UUID.randomUUID(), NOW, UUID.randomUUID(), "LOS-2026-000002",
                Money.of("10000000"), Money.of("520000"), false));
        recorder.on(new LoanApplicationApproved(UUID.randomUUID(), NOW, UUID.randomUUID(), "LOS-2026-000003",
                Money.of("60000000"), Money.of("2900000"), true));

        DistributionSummary byAnalyst = registry.get(LoanApplicationMetricsRecorder.APPROVED_AMOUNT)
                .tag("decided_by", "analyst").summary();
        DistributionSummary byCommittee = registry.get(LoanApplicationMetricsRecorder.APPROVED_AMOUNT)
                .tag("decided_by", "committee").summary();
        assertThat(byAnalyst.totalAmount()).isEqualTo(10_000_000d);
        assertThat(byCommittee.totalAmount()).isEqualTo(60_000_000d);
        assertThat(byAnalyst.getId().getBaseUnit()).isEqualTo("COP");
    }

    @Test
    void recordsDisbursedAmounts() {
        recorder.on(new LoanApplicationDisbursed(UUID.randomUUID(), NOW, UUID.randomUUID(), "LOS-2026-000004",
                Money.of("15000000")));

        DistributionSummary disbursed = registry.get(LoanApplicationMetricsRecorder.DISBURSED_AMOUNT).summary();
        assertThat(disbursed.count()).isEqualTo(1);
        assertThat(disbursed.totalAmount()).isEqualTo(15_000_000d);
    }
}
