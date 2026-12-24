package com.co.bank.credit.loan_origination_system.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * La API con el adaptador REST de la central de riesgo apuntando a un puerto donde no hay nadie escuchando:
 * después de los reintentos, la evaluación responde 503 con su código y la solicitud no cambia de estado.
 * El resto de la API sigue funcionando.
 */
@SpringBootTest(properties = {"app.risk-bureau.mode=rest", "app.risk-bureau.base-url=http://localhost:1"})
@ActiveProfiles("memory")
@AutoConfigureMockMvc
@WithAllApiRoles
class RiskBureauUnavailableApiTest {

    @Autowired
    private MockMvc mvc;

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String idOf(ResultActions result) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.data.id");
    }

    @Test
    void riskAssessmentReturns503AndTheApplicationStaysUnderReview() throws Exception {
        String productId = idOf(postJson("/api/v1/credit-products", """
                {"name": "Libre inversión", "type": "PERSONAL_LOAN", "annualInterestRate": 24,
                 "minAmount": 1000000, "maxAmount": 100000000, "minTermMonths": 12, "maxTermMonths": 60,
                 "studyFee": 80000, "requiredRequirements": ["IDENTITY_DOCUMENT"]}
                """).andExpect(status().isCreated()));
        String customerId = idOf(postJson("/api/v1/customers", """
                {"documentType": "CC", "documentNumber": "7070707750", "firstName": "Laura", "lastName": "Gómez",
                 "email": "laura@example.com", "phone": "+57 300 123 4567", "monthlyIncome": 5000000}
                """).andExpect(status().isCreated()));
        String id = idOf(postJson("/api/v1/loan-applications", """
                {"customerId": "%s", "creditProductId": "%s", "requestedAmount": 10000000, "termMonths": 24}
                """.formatted(customerId, productId)).andExpect(status().isCreated()));
        String base = "/api/v1/loan-applications/" + id;
        postJson(base + "/requirements", """
                {"requirementType": "IDENTITY_DOCUMENT", "documentReference": "cc.pdf"}""")
                .andExpect(status().isNoContent());
        mvc.perform(post(base + "/submission")).andExpect(status().isNoContent());
        postJson(base + "/study-fee-payment", """
                {"amount": 80000, "paymentReference": "PSE-001"}""").andExpect(status().isNoContent());
        String statusBefore = JsonPath.read(mvc.perform(get(base)).andReturn().getResponse().getContentAsString(),
                "$.data.status");

        mvc.perform(post(base + "/risk-assessment"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("RISK_BUREAU_UNAVAILABLE"));

        mvc.perform(get(base))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value(statusBefore))
                .andExpect(jsonPath("$.data.riskAssessment").doesNotExist());
    }
}
