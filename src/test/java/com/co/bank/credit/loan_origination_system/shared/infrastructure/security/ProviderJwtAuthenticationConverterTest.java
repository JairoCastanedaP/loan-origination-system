package com.co.bank.credit.loan_origination_system.shared.infrastructure.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ProviderJwtAuthenticationConverterTest {

    private static final URI JWKS = URI.create("http://idp.test/jwks");

    private static Jwt jwt(Map<String, Object> claims) {
        return Jwt.withTokenValue("token").header("alg", "RS256").subject("subject-id")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).claims(c -> c.putAll(claims))
                .build();
    }

    private static List<String> authorities(ProviderJwtAuthenticationConverter converter, Jwt jwt) {
        return converter.convert(jwt).getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
    }

    @Test
    void keycloakRolesAreNestedInRealmAccessAndUnknownRolesAreIgnored() {
        var converter = new ProviderJwtAuthenticationConverter("keycloak",
                new SecurityProperties.Provider("http://kc", JWKS, "realm_access.roles", "preferred_username"));
        Jwt jwt = jwt(Map.of("preferred_username", "ana.analista",
                "realm_access", Map.of("roles", List.of("analyst", "offline_access", "uma_authorization"))));

        var authentication = converter.convert(jwt);

        assertThat(authentication.getName()).isEqualTo("ana.analista");
        assertThat(authorities(converter, jwt)).containsExactly("ROLE_ANALYST");
        assertThat(converter.providerName()).isEqualTo("keycloak");
    }

    @Test
    void flatRolesClaimAsListOrAsSpaceSeparatedString() {
        var converter = new ProviderJwtAuthenticationConverter("auth-server",
                new SecurityProperties.Provider("http://as", JWKS, null, null));

        assertThat(authorities(converter, jwt(Map.of("roles", List.of("committee", "ADMIN")))))
                .containsExactly("ROLE_COMMITTEE", "ROLE_ADMIN");
        assertThat(authorities(converter, jwt(Map.of("roles", "customer analyst"))))
                .containsExactly("ROLE_CUSTOMER", "ROLE_ANALYST");
        assertThat(converter.convert(jwt(Map.of())).getName()).isEqualTo("subject-id");
    }

    @Test
    void aMissingOrMalformedRolesClaimGivesNoRoles() {
        var converter = new ProviderJwtAuthenticationConverter("keycloak",
                new SecurityProperties.Provider("http://kc", JWKS, "realm_access.roles", "preferred_username"));

        assertThat(authorities(converter, jwt(Map.of()))).isEmpty();
        assertThat(authorities(converter, jwt(Map.of("realm_access", "not-an-object")))).isEmpty();
        assertThat(authorities(converter, jwt(Map.of("realm_access", Map.of("roles", 42))))).isEmpty();
        assertThat(converter.convert(jwt(Map.of())).getName()).isEqualTo("subject-id");
    }
}
