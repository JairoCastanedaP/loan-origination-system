package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau;

/**
 * Falla transitoria al llamar a la central de riesgo: sin conexión, tiempo de espera agotado o error 5xx.
 * Es la única falla que Resilience4j reintenta y que cuenta para abrir el circuit breaker
 * ({@code retry-exceptions} y {@code record-exceptions} en application.properties). No sale de la
 * infraestructura: el adaptador la traduce a {@code RiskBureauUnavailableException}.
 */
public class RiskBureauCallException extends RuntimeException {

    public RiskBureauCallException(String message, Throwable cause) {
        super(message, cause);
    }
}
