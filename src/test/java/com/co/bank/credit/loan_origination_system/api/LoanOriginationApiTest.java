package com.co.bank.credit.loan_origination_system.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de punta a punta de la API REST: controladores, mapeo de errores, configuración de beans
 * y adaptadores en memoria. La central de riesgo simulada devuelve como score los tres últimos
 * dígitos del documento.
 */
@SpringBootTest
@ActiveProfiles("memory")
@AutoConfigureMockMvc
@WithAllApiRoles
class LoanOriginationApiTest {

    /** Los adaptadores en memoria se comparten entre pruebas: cada cliente usa un documento distinto. */
    private static final AtomicInteger DOCUMENT_SEQUENCE = new AtomicInteger(1020300);

    @Autowired
    private MockMvc mvc;

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String idOf(ResultActions result) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.data.id");
    }

    private String createProduct() throws Exception {
        return idOf(postJson("/api/v1/credit-products", """
                {"name": "Libre inversión", "type": "PERSONAL_LOAN", "annualInterestRate": 24,
                 "minAmount": 1000000, "maxAmount": 100000000, "minTermMonths": 12, "maxTermMonths": 60,
                 "studyFee": 80000, "requiredRequirements": ["IDENTITY_DOCUMENT", "EMPLOYMENT_CERTIFICATE"]}
                """).andExpect(status().isCreated()));
    }

    /** Registra un cliente cuyo score simulado es {@code score} (los tres últimos dígitos del documento). */
    private String registerCustomer(int score) throws Exception {
        String document = DOCUMENT_SEQUENCE.getAndIncrement() + "%03d".formatted(score);
        return idOf(postJson("/api/v1/customers", """
                {"documentType": "CC", "documentNumber": "%s", "firstName": "Laura", "lastName": "Gómez",
                 "email": "laura@example.com", "phone": "+57 300 123 4567", "monthlyIncome": 5000000}
                """.formatted(document)).andExpect(status().isCreated()));
    }

    private String createApplication(String customerId, String productId, String amount, int months)
            throws Exception {
        return idOf(postJson("/api/v1/loan-applications", """
                {"customerId": "%s", "creditProductId": "%s", "requestedAmount": %s, "termMonths": %d}
                """.formatted(customerId, productId, amount, months)).andExpect(status().isCreated()));
    }

    private String underReview(String customerId, String productId) throws Exception {
        String id = createApplication(customerId, productId, "10000000", 24);
        String base = "/api/v1/loan-applications/" + id;
        postJson(base + "/requirements", """
                {"requirementType": "IDENTITY_DOCUMENT", "documentReference": "cc.pdf"}""")
                .andExpect(status().isNoContent());
        postJson(base + "/requirements", """
                {"requirementType": "EMPLOYMENT_CERTIFICATE", "documentReference": "certificado.pdf"}""")
                .andExpect(status().isNoContent());
        mvc.perform(post(base + "/submission")).andExpect(status().isNoContent());
        postJson(base + "/study-fee-payment", """
                {"amount": 80000, "paymentReference": "PSE-001"}""").andExpect(status().isNoContent());
        return id;
    }

    @Test
    void completeFlowFromRegistrationToSurvey() throws Exception {
        String productId = createProduct();
        String customerId = registerCustomer(750);

        ResultActions created = postJson("/api/v1/loan-applications", """
                {"customerId": "%s", "creditProductId": "%s", "requestedAmount": 10000000, "termMonths": 24}
                """.formatted(customerId, productId))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/loan-applications/")))
                .andExpect(jsonPath("$.header.status").value(201))
                .andExpect(jsonPath("$.data.applicationNumber", startsWith(
                        "LOS-" + LocalDate.now(ZoneId.of("America/Bogota")).getYear() + "-")));
        String id = idOf(created);
        String base = "/api/v1/loan-applications/" + id;

        postJson(base + "/requirements", """
                {"requirementType": "IDENTITY_DOCUMENT", "documentReference": "cc.pdf"}""")
                .andExpect(status().isNoContent());
        postJson(base + "/requirements", """
                {"requirementType": "EMPLOYMENT_CERTIFICATE", "documentReference": "certificado.pdf"}""")
                .andExpect(status().isNoContent());
        mvc.perform(post(base + "/submission")).andExpect(status().isNoContent());
        postJson(base + "/study-fee-payment", """
                {"amount": 80000, "paymentReference": "PSE-001"}""").andExpect(status().isNoContent());

        mvc.perform(post(base + "/risk-assessment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(750))
                .andExpect(jsonPath("$.data.recommendation").value("APPROVE"));

        postJson(base + "/approval", """
                {}""").andExpect(status().isNoContent());
        mvc.perform(get(base + "/payment-plan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.installments", hasSize(24)))
                .andExpect(jsonPath("$.data.installments[23].balance").value(0.0));
        mvc.perform(post(base + "/disbursement")).andExpect(status().isNoContent());

        mvc.perform(get(base))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DISBURSED"))
                .andExpect(jsonPath("$.data.decision.followsRecommendation").value(true))
                // Quién decide y quién desembolsa salen del usuario autenticado, no del cuerpo de la petición
                .andExpect(jsonPath("$.data.decision.decidedBy").value(WithAllApiRoles.USERNAME))
                .andExpect(jsonPath("$.data.disbursement.disbursedBy").value(WithAllApiRoles.USERNAME))
                .andExpect(jsonPath("$.data.disbursement.amount").value(10000000.0))
                .andExpect(jsonPath("$.data.cancellationReason").doesNotExist());

        postJson("/api/v1/surveys", """
                {"loanApplicationId": "%s", "rating": 5, "comment": "Muy ágil"}""".formatted(id))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").exists());

        mvc.perform(get(base + "/status-history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(4)))
                .andExpect(jsonPath("$.data[0].fromStatus").value("DRAFT"))
                .andExpect(jsonPath("$.data[3].toStatus").value("DISBURSED"));
    }

    @Test
    void seededProductsAndStatisticsAreAvailable() throws Exception {
        mvc.perform(get("/api/v1/credit-products/11111111-1111-4111-8111-111111111111"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Libre inversión"));
        mvc.perform(get("/api/v1/credit-products/22222222-2222-4222-8222-222222222222"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.maxTermMonths").value(72));

        String id = underReview(registerCustomer(720), createProduct());
        postJson("/api/v1/loan-applications/" + id + "/risk-assessment", "").andExpect(status().isOk());
        postJson("/api/v1/loan-applications/" + id + "/rejection", """
                {"reason": "Ingresos no verificables"}""")
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalApplications").isNumber())
                .andExpect(jsonPath("$.data.byStatus.REJECTED").isNumber())
                .andExpect(jsonPath("$.data.rejectionReasons['Ingresos no verificables']").value(1));
    }

    @Test
    void lowScoreRecommendsRejectionAndApprovalNeedsJustification() throws Exception {
        String id = underReview(registerCustomer(450), createProduct());
        String base = "/api/v1/loan-applications/" + id;

        mvc.perform(post(base + "/risk-assessment"))
                .andExpect(jsonPath("$.data.recommendation").value("REJECT"))
                .andExpect(jsonPath("$.data.reasons[0]").value("INSUFFICIENT_SCORE"));

        postJson(base + "/approval", """
                {}""")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("RN-09a"));
    }

    @Test
    void validationErrorsReturn400WithFieldErrors() throws Exception {
        postJson("/api/v1/customers", """
                {"documentType": "CC", "documentNumber": "1020304050", "firstName": "Laura", "lastName": "Gómez",
                 "email": "no-es-correo", "phone": "3001234567", "monthlyIncome": -1}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.monthlyIncome").exists())
                .andExpect(jsonPath("$.path").value("/api/v1/customers"));
    }

    @Test
    void domainFormatErrorsReturn400() throws Exception {
        postJson("/api/v1/customers", """
                {"documentType": "CC", "documentNumber": "1020304050", "firstName": "Laura", "lastName": "Gómez",
                 "email": "laura@example.com", "phone": "12345", "monthlyIncome": 1000000}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("phone")));
    }

    @Test
    void malformedJsonAndInvalidIdReturn400() throws Exception {
        postJson("/api/v1/customers", "{ not json").andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/loan-applications/123"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("id")));
    }

    @Test
    void unknownResourcesReturn404() throws Exception {
        mvc.perform(get("/api/v1/loan-applications/3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/customers").param("documentType", "CC").param("documentNumber", "99999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void duplicateDocumentReturns409() throws Exception {
        String body = """
                {"documentType": "CC", "documentNumber": "%s", "firstName": "Laura", "lastName": "Gómez",
                 "email": "laura@example.com", "phone": "3001234567", "monthlyIncome": 1000000}
                """.formatted(DOCUMENT_SEQUENCE.getAndIncrement() + "001");
        postJson("/api/v1/customers", body).andExpect(status().isCreated());
        postJson("/api/v1/customers", body).andExpect(status().isConflict());
    }

    @Test
    void businessRulesReturn422WithTheirCode() throws Exception {
        String productId = createProduct();
        String customerId = registerCustomer(720);
        String id = createApplication(customerId, productId, "10000000", 24);

        mvc.perform(post("/api/v1/loan-applications/" + id + "/submission"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("RN-02"));
        postJson("/api/v1/loan-applications", """
                {"customerId": "%s", "creditProductId": "%s", "requestedAmount": 5000000, "termMonths": 12}
                """.formatted(customerId, productId))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("RN-12"));
    }

    @Test
    void customerCanBeFoundByDocument() throws Exception {
        String id = registerCustomer(720);

        String location = "/api/v1/customers/" + id;
        String document = JsonPath.read(mvc.perform(get(location)).andReturn().getResponse().getContentAsString(),
                "$.data.documentNumber");
        mvc.perform(get("/api/v1/customers").param("documentType", "cc").param("documentNumber", document))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id))
                .andExpect(jsonPath("$.data.fullName").value("Laura Gómez"));
    }

    @Test
    void openApiDocumentationIsPublished() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Loan Origination System API"))
                .andExpect(jsonPath("$.paths['/api/v1/loan-applications/{id}/approval']").exists());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk())
                .andExpect(header().string("Content-Type", endsWith("html")));
    }
}
