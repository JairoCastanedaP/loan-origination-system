package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.event;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationStatus;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationApproved;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationStatusChanged;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.command.EnqueueOutboxMessageCommand;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.TraceContextPropagation;
import com.co.bank.credit.loan_origination_system.survey.domain.event.SurveyAnswered;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LoanApplicationOutboxListenerTest {

    private static final String DESTINATION = "loan-application-events";
    private static final Instant NOW = Instant.parse("2026-12-21T20:00:00Z");

    private final List<EnqueueOutboxMessageCommand> enqueued = new ArrayList<>();
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final StaticListableBeanFactory noTracing = new StaticListableBeanFactory();
    private final LoanApplicationOutboxListener listener = new LoanApplicationOutboxListener(enqueued::add, jsonMapper,
            new TraceContextPropagation(noTracing.getBeanProvider(io.micrometer.tracing.Tracer.class),
                    noTracing.getBeanProvider(io.micrometer.tracing.propagation.Propagator.class)),
            DESTINATION);

    @Test
    void approvalIsEnqueuedWithTheApplicationIdAsKeyAndTheEventIdAsId() {
        UUID eventId = UUID.randomUUID();
        UUID applicationId = UUID.randomUUID();

        listener.on(new LoanApplicationApproved(eventId, NOW, applicationId, "LOS-2026-000007",
                Money.of("10000000"), Money.of("528744.37"), false));

        assertThat(enqueued).singleElement().satisfies(command -> {
            assertThat(command.eventId()).isEqualTo(eventId);
            assertThat(command.destination()).isEqualTo(DESTINATION);
            assertThat(command.messageKey()).isEqualTo(applicationId.toString());
            assertThat(command.eventType()).isEqualTo("loan-application.approved");
            assertThat(command.occurredOn()).isEqualTo(NOW);
            JsonNode json = jsonMapper.readTree(command.payload());
            assertThat(json.path("applicationNumber").asString()).isEqualTo("LOS-2026-000007");
            assertThat(json.path("details").path("monthlyInstallment").decimalValue())
                    .isEqualByComparingTo("528744.37");
        });
    }

    @Test
    void statusChangesCarryBothStatuses() {
        listener.on(new LoanApplicationStatusChanged(UUID.randomUUID(), NOW, UUID.randomUUID(), "LOS-2026-000007",
                LoanApplicationStatus.SUBMITTED, LoanApplicationStatus.UNDER_REVIEW));

        JsonNode details = jsonMapper.readTree(enqueued.getFirst().payload()).path("details");
        assertThat(details.path("from").asString()).isEqualTo("SUBMITTED");
        assertThat(details.path("to").asString()).isEqualTo("UNDER_REVIEW");
    }

    @Test
    void eventsOfOtherModulesAreNotEnqueued() {
        listener.on(new SurveyAnswered(UUID.randomUUID(), NOW, UUID.randomUUID(), UUID.randomUUID(), 5));

        assertThat(enqueued).isEmpty();
    }

    @Test
    void withoutAnActiveTraceTheMessageHasNoTraceContext() {
        listener.on(new LoanApplicationStatusChanged(UUID.randomUUID(), NOW, UUID.randomUUID(), "LOS-2026-000007",
                LoanApplicationStatus.DRAFT, LoanApplicationStatus.SUBMITTED));

        assertThat(enqueued.getFirst().traceParent()).isNull();
    }
}
