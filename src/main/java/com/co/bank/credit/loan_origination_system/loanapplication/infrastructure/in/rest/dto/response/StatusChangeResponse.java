package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(name = "StatusChangeResponse", description = "Cambio de estado de la solicitud (RF-19)")
public record StatusChangeResponse(
        @Schema(example = "SUBMITTED") String fromStatus,
        @Schema(example = "UNDER_REVIEW") String toStatus,
        Instant occurredOn) {
}
