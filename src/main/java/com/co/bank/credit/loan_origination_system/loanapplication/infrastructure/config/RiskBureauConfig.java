package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.config;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau.RestRiskBureauAdapter;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau.SimulatedRiskBureauAdapter;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

/**
 * Plug &amp; Play de la central de riesgo: {@code app.risk-bureau.mode} elige el adaptador del
 * {@link RiskBureauPort} al arrancar, sin recompilar. El caso de uso {@code AssessRiskService} recibe el puerto
 * y no sabe cuál de los dos le tocó.
 * <ul>
 *   <li>{@code simulated} (por defecto): en proceso, sin red.</li>
 *   <li>{@code rest}: cliente HTTP con timeouts, reintentos y circuit breaker. Los parámetros de Resilience4j
 *       están en {@code resilience4j.*.instances.riskBureau} (application.properties).</li>
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(RiskBureauProperties.class)
public class RiskBureauConfig {

    /** Nombre de la instancia de Retry y CircuitBreaker en las propiedades, las métricas y /actuator/health. */
    public static final String RESILIENCE_INSTANCE = "riskBureau";

    private static final Logger log = LoggerFactory.getLogger(RiskBureauConfig.class);

    @Bean
    @ConditionalOnProperty(name = "app.risk-bureau.mode", havingValue = "simulated", matchIfMissing = true)
    RiskBureauPort simulatedRiskBureauAdapter() {
        log.info("Risk bureau: simulated (in process)");
        return new SimulatedRiskBureauAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "app.risk-bureau.mode", havingValue = "rest")
    RiskBureauPort restRiskBureauAdapter(RiskBureauProperties properties,
                                         ObjectProvider<RestClient.Builder> restClientBuilder,
                                         CircuitBreakerRegistry circuitBreakers, RetryRegistry retries) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());

        // El builder de Spring Boot trae los conversores JSON y las métricas http.client.requests
        RestClient restClient = restClientBuilder.getIfAvailable(RestClient::builder)
                .baseUrl(properties.baseUrl().toString())
                .requestFactory(requestFactory)
                .build();

        log.info("Risk bureau: REST at {} (connect timeout {}, read timeout {})",
                properties.baseUrl(), properties.connectTimeout(), properties.readTimeout());
        return new RestRiskBureauAdapter(restClient, circuitBreakers.circuitBreaker(RESILIENCE_INSTANCE),
                retries.retry(RESILIENCE_INSTANCE));
    }
}
