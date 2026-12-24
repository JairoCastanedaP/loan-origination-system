package com.co.bank.credit.authserver;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * El contrato con la API de originación: un token de este servidor trae el emisor configurado, la audiencia de la
 * API, el client id como sujeto y los roles del cliente en el claim {@code roles}.
 */
@SpringBootTest(properties = {"IDP_CLIENT_SECRET=test-secret", "AUTH_SERVER_ISSUER=http://auth-server.test"})
@AutoConfigureMockMvc
class AuthServerApplicationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtDecoder jwtDecoder;

    /** Cada cliente tiene su propio secreto: el secreto base más el nombre del cliente. */
    private String tokenFor(String clientId) throws Exception {
        return request(clientId, "test-secret-" + clientId, 200);
    }

    private String request(String clientId, String secret, int expectedStatus) throws Exception {
        String body = mvc.perform(post("/oauth2/token")
                        .param("grant_type", "client_credentials")
                        .param("client_id", clientId)
                        .param("client_secret", secret))
                .andExpect(status().is(expectedStatus))
                .andReturn().getResponse().getContentAsString();
        return expectedStatus == 200 ? JsonPath.read(body, "$.access_token") : null;
    }

    @Test
    void issuesAccessTokensWithTheRolesAndAudienceTheApiExpects() throws Exception {
        Jwt token = jwtDecoder.decode(tokenFor("demo-analyst"));

        assertThat(token.getIssuer()).hasToString("http://auth-server.test");
        assertThat(token.getAudience()).containsExactly("loan-origination-api");
        assertThat(token.getSubject()).isEqualTo("demo-analyst");
        assertThat(token.getClaimAsStringList("roles")).containsExactly("analyst");
    }

    @Test
    void eachDemoClientGetsItsOwnRole() throws Exception {
        assertThat(jwtDecoder.decode(tokenFor("demo-committee")).getClaimAsStringList("roles"))
                .containsExactly("committee");
        assertThat(jwtDecoder.decode(tokenFor("demo-customer")).getClaimAsStringList("roles"))
                .containsExactly("customer");
        assertThat(jwtDecoder.decode(tokenFor("demo-admin")).getClaimAsStringList("roles"))
                .containsExactly("admin");
    }

    @Test
    void aWrongSecretGetsNoTokenNotEvenTheSecretOfAnotherClient() throws Exception {
        request("demo-analyst", "test-secret-demo-customer", 401);
    }

    @Test
    void publishesItsPublicKeysAndDiscoveryDocumentAndHealth() throws Exception {
        mvc.perform(get("/oauth2/jwks")).andExpect(status().isOk()).andExpect(jsonPath("$.keys[0].kty").value("RSA"));
        mvc.perform(get("/.well-known/openid-configuration")).andExpect(status().isOk())
                .andExpect(jsonPath("$.issuer").value("http://auth-server.test"));
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk());
        mvc.perform(get("/actuator/env")).andExpect(status().is4xxClientError());
    }
}
