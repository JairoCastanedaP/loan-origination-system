package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ExpirationResponse", description = "Resultado del vencimiento de solicitudes (RF-13)")
public record ExpirationResponse(@Schema(description = "Solicitudes vencidas", example = "2") int expired) {
}
