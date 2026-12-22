package com.co.bank.credit.loan_origination_system.notification.infrastructure.in.messaging;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.command.RegisterNotificationCommand;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanApplicationEventsKafkaConsumerTest {

    private final List<RegisterNotificationCommand> received = new ArrayList<>();
    private final LoanApplicationEventsKafkaConsumer consumer = new LoanApplicationEventsKafkaConsumer(
            command -> received.add(command), JsonMapper.builder().build());

    @Test
    void invokesTheUseCaseWithTheMessageData() {
        UUID eventId = UUID.randomUUID();
        UUID applicationId = UUID.randomUUID();

        consumer.on("""
                {"eventId": "%s", "eventType": "loan-application.approved", "version": "v1",
                 "source": "Loan Origination System", "occurredOn": "2026-12-21T20:00:00Z",
                 "loanApplicationId": "%s", "applicationNumber": "LOS-2026-000001",
                 "details": {"byCommittee": false}}
                """.formatted(eventId, applicationId));

        assertThat(received).singleElement().satisfies(c -> {
            assertThat(c.eventId()).isEqualTo(eventId);
            assertThat(c.loanApplicationId()).isEqualTo(applicationId);
            assertThat(c.eventType()).isEqualTo("loan-application.approved");
        });
    }

    @Test
    void invalidMessagesFailSoTheContainerCanSendThemToTheDeadLetterTopic() {
        assertThatThrownBy(() -> consumer.on("{ not json")).isInstanceOf(RuntimeException.class);
        assertThatThrownBy(() -> consumer.on("{\"eventType\": \"loan-application.approved\"}"))
                .isInstanceOf(RuntimeException.class);
        assertThat(received).isEmpty();
    }
}
