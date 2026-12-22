package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.CreditHistoryNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.RiskBureauUnavailableException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditScore;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Adaptador de salida que consulta el score en una central de riesgo externa por HTTP (RF-09):
 * {@code GET {base-url}/scores/{document}}. En docker-compose la central es un stub de WireMock
 * ({@code risk-bureau-stub/}).
 *
 * <p>Resiliencia con Resilience4j, en este orden: {@code Retry( CircuitBreaker( llamada HTTP ) )}.
 * <ul>
 *   <li><b>Timeouts</b> de conexión y de lectura en el cliente HTTP: una central lenta no bloquea la API.</li>
 *   <li><b>Retry:</b> reintenta solo las fallas transitorias ({@link RiskBureauCallException}).</li>
 *   <li><b>Circuit breaker:</b> si fallan muchas llamadas seguidas, deja de llamar durante un tiempo y
 *       responde de inmediato. Así no se acumulan peticiones esperando a una central caída.</li>
 * </ul>
 * Hacia la aplicación solo salen excepciones del puerto: {@link RiskBureauUnavailableException} (503) y
 * {@link CreditHistoryNotFoundException} (404). Los casos de uso no saben que existe HTTP ni Resilience4j.
 */
public class RestRiskBureauAdapter implements RiskBureauPort {

    private static final Logger log = LoggerFactory.getLogger(RestRiskBureauAdapter.class);

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public RestRiskBureauAdapter(RestClient restClient, CircuitBreaker circuitBreaker, Retry retry) {
        this.restClient = Objects.requireNonNull(restClient, "restClient cannot be null");
        this.circuitBreaker = Objects.requireNonNull(circuitBreaker, "circuitBreaker cannot be null");
        this.retry = Objects.requireNonNull(retry, "retry cannot be null");
    }

    @Override
    public CreditScore consultScore(DocumentNumber document) {
        String number = document.getNumber();
        Supplier<RiskBureauScoreResponse> resilientCall =
                Retry.decorateSupplier(retry, CircuitBreaker.decorateSupplier(circuitBreaker, () -> fetch(number)));
        try {
            return CreditScore.of(resilientCall.get().score());
        } catch (CallNotPermittedException e) {
            log.warn("Risk bureau circuit breaker is {}: call rejected without contacting the service",
                    circuitBreaker.getState());
            throw new RiskBureauUnavailableException(
                    "The risk bureau is temporarily unavailable (circuit breaker open); try again later");
        } catch (RiskBureauCallException e) {
            // El detalle técnico (URL interna, causa) queda en el log; al cliente solo le llega un mensaje genérico
            log.warn("Risk bureau failed after {} attempts: {}", retry.getRetryConfig().getMaxAttempts(),
                    e.getMessage());
            throw new RiskBureauUnavailableException("The risk bureau did not respond; try again later");
        }
    }

    /** Una llamada HTTP, sin reintentos: clasifica la respuesta para Retry y CircuitBreaker. */
    private RiskBureauScoreResponse fetch(String number) {
        try {
            RiskBureauScoreResponse response = restClient.get()
                    .uri("/scores/{document}", number)
                    .retrieve()
                    .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), (request, reply) -> {
                        throw new CreditHistoryNotFoundException(number);
                    })
                    .body(RiskBureauScoreResponse.class);
            if (response == null || response.score() == null) {
                throw new RiskBureauUnavailableException("The risk bureau returned a response without score");
            }
            return response;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().is5xxServerError()) {
                throw new RiskBureauCallException("HTTP " + e.getStatusCode().value(), e);
            }
            // Otro 4xx: error de integración, no transitorio. No se reintenta ni abre el circuito.
            throw new RiskBureauUnavailableException(
                    "The risk bureau rejected the request: HTTP " + e.getStatusCode().value());
        } catch (ResourceAccessException e) {
            // Conexión rechazada o tiempo de espera agotado
            throw new RiskBureauCallException(e.getMessage(), e);
        }
    }
}
