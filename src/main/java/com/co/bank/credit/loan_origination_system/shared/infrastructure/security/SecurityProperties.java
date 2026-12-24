package com.co.bank.credit.loan_origination_system.shared.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.util.Map;
import java.util.Objects;

/**
 * Proveedores de identidad en los que confía la API ({@code app.security.*}).
 * <p>
 * Cada proveedor se describe solo con datos: cuál es su emisor, dónde publica sus claves y en qué claim del token
 * pone los roles. Agregar otro proveedor (Auth0, Okta, Entra ID, Cognito...) es agregar un bloque de propiedades, sin
 * tocar código.
 *
 * @param audience  valor que debe traer el claim {@code aud}: el token tiene que haber sido emitido para esta API
 * @param providers proveedores por nombre
 */
@ConfigurationProperties("app.security")
public record SecurityProperties(String audience, Map<String, Provider> providers) {

    public SecurityProperties {
        Objects.requireNonNull(audience, "app.security.audience is required");
        providers = providers == null ? Map.of() : Map.copyOf(providers);
        if (providers.isEmpty()) {
            throw new IllegalStateException("Configure at least one identity provider in app.security.providers");
        }
    }

    /**
     * @param issuer        valor exacto del claim {@code iss}; identifica al proveedor que firmó el token
     * @param jwkSetUri     dónde descargar sus claves públicas (JWKS). Puede ser una dirección interna distinta del
     *                      emisor: en Docker el emisor es {@code localhost} y las claves se leen por la red interna
     * @param rolesClaim    ruta del claim con la lista de roles, con puntos para claims anidados
     *                      (Keycloak: {@code realm_access.roles}; Spring Authorization Server: {@code roles})
     * @param usernameClaim claim con el nombre de quien llama, que queda registrado como actor
     */
    public record Provider(String issuer, URI jwkSetUri, String rolesClaim, String usernameClaim) {

        public Provider {
            Objects.requireNonNull(issuer, "issuer is required");
            Objects.requireNonNull(jwkSetUri, "jwk-set-uri is required");
            rolesClaim = rolesClaim == null || rolesClaim.isBlank() ? "roles" : rolesClaim;
            usernameClaim = usernameClaim == null || usernameClaim.isBlank() ? "sub" : usernameClaim;
        }
    }
}
