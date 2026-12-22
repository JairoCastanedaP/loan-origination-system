package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.messaging.kafka;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationStatus;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationApproved;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationStatusChanged;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;
import com.co.bank.credit.loan_origination_system.survey.domain.event.SurveyAnswered;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoanApplicationEventKafkaPublisherTest {

    private static final String TOPIC = "loan-application-events";
    private static final Instant NOW = Instant.parse("2026-12-21T20:00:00Z");

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final LoanApplicationEventKafkaPublisher publisher =
            new LoanApplicationEventKafkaPublisher(kafkaTemplate, jsonMapper, TOPIC);

    @Test
    void publishesApprovalWithTheApplicationIdAsKey() {
        UUID applicationId = UUID.randomUUID();
        when(kafkaTemplate.send(eq(TOPIC), anyString(), anyString())).thenReturn(CompletableFuture.completedFuture(null));
        var captor = org.mockito.ArgumentCaptor.forClass(String.class);

        publisher.on(new LoanApplicationApproved(UUID.randomUUID(), NOW, applicationId, "LOS-2026-000007",
                Money.of("10000000"), Money.of("528744.37"), false));

        verify(kafkaTemplate).send(eq(TOPIC), eq(applicationId.toString()), captor.capture());
        JsonNode json = jsonMapper.readTree(captor.getValue());
        assertThat(json.path("eventType").asString()).isEqualTo("loan-application.approved");
        assertThat(json.path("applicationNumber").asString()).isEqualTo("LOS-2026-000007");
        assertThat(json.path("details").path("monthlyInstallment").decimalValue()).isEqualByComparingTo("528744.37");
        assertThat(json.path("details").path("byCommittee").asBoolean()).isFalse();
    }

    @Test
    void statusChangesCarryBothStatuses() {
        when(kafkaTemplate.send(eq(TOPIC), anyString(), anyString())).thenReturn(CompletableFuture.completedFuture(null));
        var captor = org.mockito.ArgumentCaptor.forClass(String.class);

        publisher.on(new LoanApplicationStatusChanged(UUID.randomUUID(), NOW, UUID.randomUUID(), "LOS-2026-000007",
                LoanApplicationStatus.SUBMITTED, LoanApplicationStatus.UNDER_REVIEW));

        verify(kafkaTemplate).send(eq(TOPIC), anyString(), captor.capture());
        JsonNode details = jsonMapper.readTree(captor.getValue()).path("details");
        assertThat(details.path("from").asString()).isEqualTo("SUBMITTED");
        assertThat(details.path("to").asString()).isEqualTo("UNDER_REVIEW");
    }

    @Test
    void eventsOfOtherModulesAreNotPublished() {
        publisher.on(new SurveyAnswered(UUID.randomUUID(), NOW, UUID.randomUUID(), UUID.randomUUID(), 5));

        verify(kafkaTemplate, never()).send(anyString(), anyString(), anyString());
    }

    @Test
    void kafkaFailuresDoNotBreakTheBusinessOperation() {
        when(kafkaTemplate.send(eq(TOPIC), anyString(), anyString()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker down")));

        publisher.on(new LoanApplicationStatusChanged(UUID.randomUUID(), NOW, UUID.randomUUID(), "LOS-2026-000007",
                LoanApplicationStatus.DRAFT, LoanApplicationStatus.SUBMITTED));

        verify(kafkaTemplate).send(eq(TOPIC), anyString(), anyString());
    }
}
