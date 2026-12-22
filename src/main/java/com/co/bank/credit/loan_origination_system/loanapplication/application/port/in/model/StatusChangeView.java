package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Un cambio de estado en el seguimiento de la solicitud (RF-19).
 */
public record StatusChangeView(UUID loanApplicationId, String applicationNumber, String fromStatus,
                               String toStatus, Instant occurredOn) {
}
