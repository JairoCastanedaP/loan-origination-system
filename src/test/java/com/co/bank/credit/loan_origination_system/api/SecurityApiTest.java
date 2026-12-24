package com.co.bank.credit.loan_origination_system.api;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Seguridad del adaptador REST de punta a punta.
 * <p>
 * Dos proveedores de identidad de prueba firman tokens reales con claves distintas y con la forma de claims de
 * Keycloak y de Spring Authorization Server; WireMock publica sus claves (JWKS) como lo haría cada proveedor. Así se
 * prueban la firma, el emisor, la audiencia, la expiración, la traducción de roles y la matriz de permisos.
 */
@SpringBootTest
@ActiveProfiles("memory")
@AutoConfigureMockMvc
class SecurityApiTest {

    private static final TestIdentityProvider KEYCLOAK =
            new TestIdentityProvider("http://keycloak.test/realms/loan-origination");
    private static final TestIdentityProvider AUTH_SERVER = new TestIdentityProvider("http://auth-server.test");
    private static final List<String> ROLES = List.of("CUSTOMER", "ANALYST", "COMMITTEE", "ADMIN");
    private static final AtomicInteger DOCUMENTS = new AtomicInteger(5020300);

    @RegisterExtension
    static final WireMockExtension identityProviders = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void trustedProviders(DynamicPropertyRegistry registry) {
        registry.add("app.security.providers.keycloak.issuer", KEYCLOAK::issuer);
        registry.add("app.security.providers.keycloak.jwk-set-uri",
                () -> identityProviders.baseUrl() + "/keycloak/certs");
        registry.add("app.security.providers.auth-server.issuer", AUTH_SERVER::issuer);
        registry.add("app.security.providers.auth-server.jwk-set-uri",
                () -> identityProviders.baseUrl() + "/auth-server/jwks");
    }

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void publishKeys() {
        identityProviders.stubFor(get("/keycloak/certs").willReturn(okJson(KEYCLOAK.jwks())));
        identityProviders.stubFor(get("/auth-server/jwks").willReturn(okJson(AUTH_SERVER.jwks())));
    }

    private ResultActions call(HttpMethod method, String url, String token, String body) throws Exception {
        MockHttpServletRequestBuilder request = request(method, url);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(body);
        }
        return mvc.perform(request);
    }

    private static String idOf(ResultActions result) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.data.id");
    }

    // ------------------------------------------------------------------ autenticación

    @Test
    void withoutATokenTheApiAnswers401InItsOwnErrorFormat() throws Exception {
        call(HttpMethod.GET, "/api/v1/loan-applications/" + UUID.randomUUID(), null, null)
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Se requiere un token de acceso válido"))
                .andExpect(jsonPath("$.path", startsWith("/api/v1/loan-applications/")))
                .andExpect(header().exists("X-Trace-Id"));
    }

    @Test
    void healthProbesAndApiDocumentationArePublic() throws Exception {
        call(HttpMethod.GET, "/livez", null, null).andExpect(status().isOk());
        call(HttpMethod.GET, "/readyz", null, null).andExpect(status().isOk());
        call(HttpMethod.GET, "/v3/api-docs", null, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes['bearer-jwt'].scheme").value("bearer"));
        call(HttpMethod.GET, "/actuator/metrics", null, null).andExpect(status().isUnauthorized());
    }

    @Test
    void tokensFromBothProvidersAreAcceptedAtTheSameTime() throws Exception {
        call(HttpMethod.GET, "/api/v1/statistics", KEYCLOAK.keycloakToken("admin.keycloak", "admin"), null)
                .andExpect(status().isOk());
        call(HttpMethod.GET, "/api/v1/statistics", AUTH_SERVER.authServerToken("admin.spring", "admin"), null)
                .andExpect(status().isOk());
    }

    @Test
    void aTokenFromAnUnknownIssuerIsRejected() throws Exception {
        TestIdentityProvider stranger = new TestIdentityProvider("http://evil.test");

        call(HttpMethod.GET, "/api/v1/statistics", stranger.keycloakToken("admin", "admin"), null)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aTokenThatClaimsATrustedIssuerButIsSignedWithAnotherKeyIsRejected() throws Exception {
        // Firmado con la clave de auth-server, pero dice venir de Keycloak: la firma no coincide con el JWKS de Keycloak
        String forged = AUTH_SERVER.token(c -> c.issuer(KEYCLOAK.issuer())
                .claim("realm_access", java.util.Map.of("roles", List.of("admin"))));

        call(HttpMethod.GET, "/api/v1/statistics", forged, null).andExpect(status().isUnauthorized());
    }

    @Test
    void expiredTokensAndTokensForAnotherApiAreRejected() throws Exception {
        Instant past = Instant.now().minus(Duration.ofHours(1));
        String expired = KEYCLOAK.token(c -> c.issueTime(Date.from(past.minusSeconds(300)))
                .expirationTime(Date.from(past)).claim("realm_access", java.util.Map.of("roles", List.of("admin"))));
        String otherAudience = KEYCLOAK.token(c -> c.audience("another-api")
                .claim("realm_access", java.util.Map.of("roles", List.of("admin"))));

        call(HttpMethod.GET, "/api/v1/statistics", expired, null).andExpect(status().isUnauthorized());
        call(HttpMethod.GET, "/api/v1/statistics", otherAudience, null).andExpect(status().isUnauthorized());
        call(HttpMethod.GET, "/api/v1/statistics", "not-a-jwt", null).andExpect(status().isUnauthorized());
    }

    // ------------------------------------------------------------------ autorización

    @Test
    void aValidTokenWithoutTheRequiredRoleGets403InTheApiErrorFormat() throws Exception {
        call(HttpMethod.GET, "/api/v1/statistics", AUTH_SERVER.authServerToken("laura", "customer"), null)
                .andExpect(status().isForbidden())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Su rol no tiene permiso para esta operación"));
    }

    @Test
    void routesThatAreNotInThePermissionMatrixAreClosed() throws Exception {
        call(HttpMethod.DELETE, "/api/v1/customers/" + UUID.randomUUID(),
                KEYCLOAK.keycloakToken("root", "admin", "analyst", "committee", "customer"), null)
                .andExpect(status().isForbidden());
    }

    static Stream<Arguments> permissionMatrix() {
        String loan = "/api/v1/loan-applications/" + UUID.randomUUID();
        String all = String.join(",", ROLES);
        return Stream.of(
                Arguments.of("POST", "/api/v1/credit-products", "ADMIN"),
                Arguments.of("GET", "/api/v1/credit-products/" + UUID.randomUUID(), all),
                Arguments.of("GET", "/api/v1/statistics", "ADMIN"),
                Arguments.of("POST", "/api/v1/loan-applications/expirations", "ADMIN"),
                Arguments.of("GET", "/actuator/metrics", "ADMIN"),
                Arguments.of("POST", "/api/v1/customers", "CUSTOMER"),
                Arguments.of("GET", "/api/v1/customers/" + UUID.randomUUID(), all),
                Arguments.of("POST", "/api/v1/loan-applications", "CUSTOMER"),
                Arguments.of("POST", loan + "/requirements", "CUSTOMER"),
                Arguments.of("POST", loan + "/submission", "CUSTOMER"),
                Arguments.of("POST", loan + "/study-fee-payment", "CUSTOMER"),
                Arguments.of("POST", loan + "/remediation", "CUSTOMER"),
                Arguments.of("POST", loan + "/cancellation", "CUSTOMER"),
                Arguments.of("POST", "/api/v1/surveys", "CUSTOMER"),
                Arguments.of("POST", loan + "/risk-assessment", "ANALYST"),
                Arguments.of("POST", loan + "/observations", "ANALYST"),
                Arguments.of("POST", loan + "/review-resumption", "ANALYST"),
                Arguments.of("POST", loan + "/committee-escalation", "ANALYST"),
                Arguments.of("POST", loan + "/disbursement", "ANALYST"),
                Arguments.of("POST", loan + "/approval", "ANALYST,COMMITTEE"),
                Arguments.of("POST", loan + "/rejection", "ANALYST,COMMITTEE"),
                Arguments.of("GET", loan, all),
                Arguments.of("GET", loan + "/payment-plan", all),
                Arguments.of("GET", loan + "/status-history", all),
                Arguments.of("GET", loan + "/notifications", all));
    }

    /**
     * Para cada ruta y cada rol: si el rol está permitido, la petición pasa la seguridad (la respuesta puede ser 404 o
     * 400 porque los datos son de mentira, pero nunca 401 ni 403); si no, 403.
     */
    @ParameterizedTest(name = "{0} {1} -> {2}")
    @MethodSource("permissionMatrix")
    void permissionMatrix(String method, String url, String allowedRoles) throws Exception {
        Set<String> allowed = Set.of(allowedRoles.split(","));
        for (String role : ROLES) {
            int status = mvc.perform(request(HttpMethod.valueOf(method), url)
                            .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role)))
                            .contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andReturn().getResponse().getStatus();
            if (allowed.contains(role)) {
                assertThat(status).as("%s %s as %s", method, url, role).isNotIn(401, 403);
            } else {
                assertThat(status).as("%s %s as %s", method, url, role).isEqualTo(403);
            }
        }
    }

    // ------------------------------------------------------------------ RN-07b con identidades reales

    /**
     * Un flujo con usuarios de los dos proveedores: el cliente viene de Spring Authorization Server y el analista y el
     * comité de Keycloak. El rol de analista alcanza para la ruta de aprobación, pero no para decidir una solicitud
     * que está en comité: eso lo decide el dominio (RN-07b). Quien decide queda registrado con su usuario del token.
     */
    @Test
    void onlyTheCommitteeDecidesAnApplicationInCommitteeAndTheDeciderComesFromTheToken() throws Exception {
        String customer = AUTH_SERVER.authServerToken("laura.cliente", "customer");
        String admin = KEYCLOAK.keycloakToken("admin", "admin");
        String analyst = KEYCLOAK.keycloakToken("ana.analista", "analyst");
        String committee = KEYCLOAK.keycloakToken("carlos.comite", "committee");

        String productId = idOf(call(HttpMethod.POST, "/api/v1/credit-products", admin, """
                {"name": "Vivienda", "type": "PERSONAL_LOAN", "annualInterestRate": 18,
                 "minAmount": 1000000, "maxAmount": 200000000, "minTermMonths": 12, "maxTermMonths": 120,
                 "studyFee": 80000, "requiredRequirements": ["IDENTITY_DOCUMENT"]}""")
                .andExpect(status().isCreated()));
        String customerId = idOf(call(HttpMethod.POST, "/api/v1/customers", customer, """
                {"documentType": "CC", "documentNumber": "%s800", "firstName": "Laura", "lastName": "Gómez",
                 "email": "laura@example.com", "phone": "+57 300 123 4567", "monthlyIncome": 30000000}
                """.formatted(DOCUMENTS.getAndIncrement())).andExpect(status().isCreated()));
        String id = idOf(call(HttpMethod.POST, "/api/v1/loan-applications", customer, """
                {"customerId": "%s", "creditProductId": "%s", "requestedAmount": 80000000, "termMonths": 120}
                """.formatted(customerId, productId)).andExpect(status().isCreated()));
        String base = "/api/v1/loan-applications/" + id;
        call(HttpMethod.POST, base + "/requirements", customer, """
                {"requirementType": "IDENTITY_DOCUMENT", "documentReference": "cc.pdf"}""")
                .andExpect(status().isNoContent());
        call(HttpMethod.POST, base + "/submission", customer, null).andExpect(status().isNoContent());
        call(HttpMethod.POST, base + "/study-fee-payment", customer, """
                {"amount": 80000, "paymentReference": "PSE-77"}""").andExpect(status().isNoContent());
        call(HttpMethod.POST, base + "/risk-assessment", analyst, null).andExpect(status().isOk());
        call(HttpMethod.POST, base + "/committee-escalation", analyst, null).andExpect(status().isNoContent());

        String decision = """
                {"justification": "Ingresos altos y estables"}""";
        call(HttpMethod.POST, base + "/approval", analyst, decision)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("RN-07b"));
        call(HttpMethod.POST, base + "/approval", committee, decision).andExpect(status().isNoContent());

        call(HttpMethod.GET, base, customer, null)
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.decision.byCommittee").value(true))
                .andExpect(jsonPath("$.data.decision.decidedBy").value("carlos.comite"));
    }
}
