package com.co.bank.credit.loan_origination_system.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.micrometer.tracing.test.autoconfigure.AutoConfigureTracing;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Observabilidad de la API con el tracing encendido (en las demás pruebas Spring Boot lo apaga):
 * el traceId llega al cliente en el header y en los errores, los casos de uso quedan medidos y las probes
 * de Kubernetes responden.
 */
@SpringBootTest
@ActiveProfiles("memory")
@AutoConfigureMockMvc
@AutoConfigureTracing
@AutoConfigureMetrics
@WithAllApiRoles
class ObservabilityApiTest {

    private static final String TRACE_ID = "[0-9a-f]{32}";

    @Autowired
    private MockMvc mvc;

    @Test
    void everyResponseCarriesItsTraceIdAndErrorsRepeatItInTheBody() throws Exception {
        MockHttpServletResponse response = mvc.perform(get("/api/v1/customers/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andReturn().getResponse();

        String header = response.getHeader("X-Trace-Id");
        assertThat(header).matches(TRACE_ID);
        String bodyTraceId = JsonPath.read(response.getContentAsString(), "$.traceId");
        assertThat(bodyTraceId).isEqualTo(header);
    }

    @Test
    void anUnsupportedMethodIs405NotAnInternalError() throws Exception {
        mvc.perform(get("/api/v1/credit-products"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.traceId").isNotEmpty());
    }

    @Test
    void eachRequestHasItsOwnTraceId() throws Exception {
        String first = mvc.perform(get("/actuator/health")).andReturn().getResponse().getHeader("X-Trace-Id");
        String second = mvc.perform(get("/actuator/health")).andReturn().getResponse().getHeader("X-Trace-Id");

        assertThat(first).matches(TRACE_ID);
        assertThat(second).matches(TRACE_ID).isNotEqualTo(first);
    }

    @Test
    void useCaseCallsAreMeasuredByUseCaseAndOutcome() throws Exception {
        mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content("""
                {"documentType": "CC", "documentNumber": "9090909750", "firstName": "Ana", "lastName": "Ruiz",
                 "email": "ana@example.com", "phone": "+57 300 765 4321", "monthlyIncome": 4000000}
                """)).andExpect(status().isCreated());
        mvc.perform(get("/api/v1/customers/" + UUID.randomUUID())).andExpect(status().isNotFound());

        mvc.perform(get("/actuator/metrics/loan.use-case")
                        .param("tag", "use_case:RegisterCustomerService").param("tag", "error:none"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurements[?(@.statistic == 'COUNT')].value").value(1.0));
        mvc.perform(get("/actuator/metrics/loan.use-case")
                        .param("tag", "use_case:FindCustomerByIdService").param("tag", "error:CustomerNotFoundException"))
                .andExpect(status().isOk());
    }

    @Test
    void kubernetesProbesAreAvailable() throws Exception {
        mvc.perform(get("/livez")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/readyz")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }
}
