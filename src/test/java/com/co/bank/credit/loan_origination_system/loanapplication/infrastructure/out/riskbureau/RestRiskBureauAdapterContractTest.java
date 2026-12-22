package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/**
 * El contrato de la central de riesgo contra el adaptador REST. WireMock carga los mismos stubs que usa
 * docker-compose ({@code risk-bureau-stub/mappings}), así que también se prueba la central simulada.
 */
class RestRiskBureauAdapterContractTest extends RiskBureauPortContractTest {

    @RegisterExtension
    static final WireMockExtension riskBureau = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort().usingFilesUnderDirectory("risk-bureau-stub").globalTemplating(true))
            .build();

    @Override
    protected RiskBureauPort adapter() {
        RestClient client = RestClient.builder().baseUrl(riskBureau.baseUrl()).build();
        return new RestRiskBureauAdapter(client, CircuitBreaker.ofDefaults("contract"), Retry.ofDefaults("contract"));
    }
}
