package com.co.bank.credit.loan_origination_system.notification.application;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.command.RegisterNotificationCommand;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.model.NotificationView;
import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationRepositoryPort;
import com.co.bank.credit.loan_origination_system.notification.application.service.FindNotificationsService;
import com.co.bank.credit.loan_origination_system.notification.application.service.RegisterNotificationService;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.query.FindNotificationsQuery;
import com.co.bank.credit.loan_origination_system.shared.application.exception.InvalidCommandException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegisterNotificationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-21T20:00:00Z");

    private final List<NotificationView> saved = new ArrayList<>();
    private final List<String> sent = new ArrayList<>();
    private final NotificationRepositoryPort repository = new NotificationRepositoryPort() {
        @Override
        public boolean existsByEventId(UUID eventId) {
            return saved.stream().anyMatch(n -> n.eventId().equals(eventId));
        }

        @Override
        public void save(NotificationView notification) {
            saved.add(notification);
        }

        @Override
        public List<NotificationView> findByLoanApplication(UUID loanApplicationId) {
            return saved.stream().filter(n -> n.loanApplicationId().equals(loanApplicationId)).toList();
        }
    };
    private final RegisterNotificationService service = new RegisterNotificationService(repository,
            (number, message) -> sent.add(number + ": " + message), Clock.fixed(NOW, ZoneOffset.UTC));

    private static RegisterNotificationCommand event(UUID eventId, String type, UUID applicationId) {
        return new RegisterNotificationCommand(eventId, type, applicationId, "LOS-2026-000001", NOW);
    }

    @Test
    void notifiesRelevantEvents() {
        UUID applicationId = UUID.randomUUID();

        assertThat(service.register(event(UUID.randomUUID(), "loan-application.approved", applicationId))).isTrue();

        assertThat(sent).containsExactly("LOS-2026-000001: Tu crédito fue aprobado");
        assertThat(new FindNotificationsService(repository).findByLoanApplication(
                new FindNotificationsQuery(applicationId))).singleElement()
                .satisfies(n -> assertThat(n.sentAt()).isEqualTo(NOW));
    }

    @Test
    void isIdempotentWhenTheSameEventArrivesTwice() {
        UUID eventId = UUID.randomUUID();
        UUID applicationId = UUID.randomUUID();

        assertThat(service.register(event(eventId, "loan-application.submitted", applicationId))).isTrue();
        assertThat(service.register(event(eventId, "loan-application.submitted", applicationId))).isFalse();

        assertThat(sent).hasSize(1);
        assertThat(saved).hasSize(1);
    }

    @Test
    void ignoresEventsThatAreNotNotified() {
        assertThat(service.register(event(UUID.randomUUID(), "loan-application.status-changed",
                UUID.randomUUID()))).isFalse();

        assertThat(sent).isEmpty();
    }

    @Test
    void commandRequiresTheEventId() {
        assertThatThrownBy(() -> new RegisterNotificationCommand(null, "loan-application.approved",
                UUID.randomUUID(), "LOS-2026-000001", NOW)).isInstanceOf(InvalidCommandException.class);
    }
}
