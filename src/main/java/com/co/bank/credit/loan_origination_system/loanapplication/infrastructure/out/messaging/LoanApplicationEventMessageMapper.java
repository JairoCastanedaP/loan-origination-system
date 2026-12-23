package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.messaging;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationApproved;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationDisbursed;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationExpired;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationObserved;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationRejected;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationRemediated;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationStatusChanged;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationSubmitted;
import com.co.bank.credit.loan_origination_system.shared.domain.kernel.DomainEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Convierte los eventos de dominio de la solicitud en mensajes de integración. Los eventos de otros
 * módulos no se publican en este destino.
 */
public final class LoanApplicationEventMessageMapper {

    private LoanApplicationEventMessageMapper() {
    }

    public static Optional<LoanApplicationEventMessage> toMessage(DomainEvent event) {
        return switch (event) {
            case LoanApplicationStatusChanged e -> message(e, e.eventId(), e.applicationId(), e.applicationNumber(),
                    details("from", e.from().name(), "to", e.to().name()));
            case LoanApplicationSubmitted e -> message(e, e.eventId(), e.applicationId(), e.applicationNumber(),
                    details("customerId", e.customerId()));
            case LoanApplicationObserved e -> message(e, e.eventId(), e.applicationId(), e.applicationNumber(),
                    details("description", e.description(), "remediationDueAt", e.remediationDueAt()));
            case LoanApplicationRemediated e -> message(e, e.eventId(), e.applicationId(), e.applicationNumber(),
                    Map.of());
            case LoanApplicationApproved e -> message(e, e.eventId(), e.applicationId(), e.applicationNumber(),
                    details("amount", e.amount().getAmount(), "monthlyInstallment",
                            e.monthlyInstallment().getAmount(), "byCommittee", e.byCommittee()));
            case LoanApplicationRejected e -> message(e, e.eventId(), e.applicationId(), e.applicationNumber(),
                    details("reason", e.reason()));
            case LoanApplicationDisbursed e -> message(e, e.eventId(), e.applicationId(), e.applicationNumber(),
                    details("amount", e.amount().getAmount()));
            case LoanApplicationExpired e -> message(e, e.eventId(), e.applicationId(), e.applicationNumber(),
                    Map.of());
            default -> Optional.empty();
        };
    }

    private static Optional<LoanApplicationEventMessage> message(DomainEvent event, UUID eventId, UUID applicationId,
                                                                 String applicationNumber, Map<String, Object> details) {
        return Optional.of(new LoanApplicationEventMessage(eventId, event.eventType(), event.version(),
                event.systemName(), event.occurredOn(), applicationId, applicationNumber, details));
    }

    private static Map<String, Object> details(Object... keyValues) {
        Map<String, Object> details = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            details.put((String) keyValues[i], keyValues[i + 1]);
        }
        return details;
    }
}
