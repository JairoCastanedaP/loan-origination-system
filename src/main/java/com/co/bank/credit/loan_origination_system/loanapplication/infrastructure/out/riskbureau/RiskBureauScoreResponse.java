package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Respuesta de {@code GET /scores/{document}} de la central de riesgo. Es un DTO de infraestructura:
 * el adaptador lo traduce a {@code CreditScore} y no sale de este paquete.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RiskBureauScoreResponse(String document, Integer score) {
}
