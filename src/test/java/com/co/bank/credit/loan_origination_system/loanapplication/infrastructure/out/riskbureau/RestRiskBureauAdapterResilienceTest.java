package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.CreditHistoryNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.RiskBureauUnavailableException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.config.RiskBureauConfig;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentType;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.springboot.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot.retry.autoconfigure.RetryAutoConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serviceUnavailable;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Resiliencia del adaptador REST con la configuración real de application.properties (reintentos, circuit
 * breaker y timeouts de {@code RiskBureauConfig}), contra un WireMock que simula fallas de la central.
 * Solo el timeout de lectura se acorta para que la prueba sea rápida.
 */
@SpringBootTest(classes = RiskBureauConfig.class, webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {"app.risk-bureau.mode=rest", "app.risk-bureau.read-timeout=300ms"})
@ImportAutoConfiguration({CircuitBreakerAutoConfiguration.class, RetryAutoConfiguration.class})
class RestRiskBureauAdapterResilienceTest {

    private static final String SCORES = "/scores/.*";

    @RegisterExtension
    static final WireMockExtension riskBureau = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void riskBureauUrl(DynamicPropertyRegistry registry) {
        registry.add("app.risk-bureau.base-url", riskBureau::baseUrl);
    }

    @Autowired
    private RiskBureauPort adapter;

    @Autowired
    private CircuitBreakerRegistry circuitBreakers;

    private CircuitBreaker circuitBreaker() {
        return circuitBreakers.circuitBreaker(RiskBureauConfig.RESILIENCE_INSTANCE);
    }

    private static DocumentNumber document() {
        return DocumentNumber.of(DocumentType.CC, "1020304750");
    }

    private static int requestsReceived() {
        return riskBureau.findAll(getRequestedFor(urlPathMatching(SCORES))).size();
    }

    @BeforeEach
    void resetState() {
        riskBureau.resetAll();
        circuitBreaker().reset();
    }

    @Test
    void theRestAdapterIsSelectedByProperty() {
        assertThat(adapter).isInstanceOf(RestRiskBureauAdapter.class);
    }

    @Test
    void transientErrorsAreRetriedUntilTheBureauAnswers() {
        riskBureau.stubFor(get(urlPathMatching(SCORES)).inScenario("recovers").whenScenarioStateIs(STARTED)
                .willReturn(serviceUnavailable()).willSetStateTo("second"));
        riskBureau.stubFor(get(urlPathMatching(SCORES)).inScenario("recovers").whenScenarioStateIs("second")
                .willReturn(serviceUnavailable()).willSetStateTo("third"));
        riskBureau.stubFor(get(urlPathMatching(SCORES)).inScenario("recovers").whenScenarioStateIs("third")
                .willReturn(okJson("{\"document\": \"1020304750\", \"score\": 750}")));

        assertThat(adapter.consultScore(document()).getValue()).isEqualTo(750);
        assertThat(requestsReceived()).isEqualTo(3);
    }

    @Test
    void aBureauThatKeepsFailingEndsInUnavailableAfterThreeAttempts() {
        riskBureau.stubFor(get(urlPathMatching(SCORES)).willReturn(serviceUnavailable()));

        assertThatThrownBy(() -> adapter.consultScore(document()))
                .isInstanceOf(RiskBureauUnavailableException.class)
                .hasMessageContaining("did not respond")
                .hasMessageNotContaining(riskBureau.baseUrl());
        assertThat(requestsReceived()).isEqualTo(3);
    }

    @Test
    void aSlowBureauIsCutByTheReadTimeout() {
        riskBureau.stubFor(get(urlPathMatching(SCORES))
                .willReturn(okJson("{\"score\": 750}").withFixedDelay(1_500)));

        long start = System.nanoTime();
        assertThatThrownBy(() -> adapter.consultScore(document())).isInstanceOf(RiskBureauUnavailableException.class);
        long elapsedMillis = (System.nanoTime() - start) / 1_000_000;

        // 3 intentos de ~300 ms + esperas de 200 y 400 ms: muy por debajo de 3 × 1,5 s
        assertThat(elapsedMillis).isLessThan(3_000);
    }

    @Test
    void documentWithoutHistoryIsNotRetriedNorCountedAsAFailure() {
        riskBureau.stubFor(get(urlPathMatching(SCORES)).willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> adapter.consultScore(document())).isInstanceOf(CreditHistoryNotFoundException.class);
        assertThat(requestsReceived()).isEqualTo(1);
        assertThat(circuitBreaker().getMetrics().getNumberOfFailedCalls()).isZero();
    }

    @Test
    void theCircuitOpensAndRejectsCallsWithoutContactingTheBureau() {
        riskBureau.stubFor(get(urlPathMatching(SCORES)).willReturn(serviceUnavailable()));

        // Dos consultas fallidas = 6 intentos fallidos: supera el mínimo de 5 llamadas con 100 % de fallos
        for (int i = 0; i < 2; i++) {
            assertThatThrownBy(() -> adapter.consultScore(document())).isInstanceOf(RiskBureauUnavailableException.class);
        }
        assertThat(circuitBreaker().getState()).isEqualTo(CircuitBreaker.State.OPEN);
        int requestsBeforeOpen = requestsReceived();

        assertThatThrownBy(() -> adapter.consultScore(document()))
                .isInstanceOf(RiskBureauUnavailableException.class)
                .hasMessageContaining("circuit breaker open");
        assertThat(requestsReceived()).isEqualTo(requestsBeforeOpen);
    }
}
