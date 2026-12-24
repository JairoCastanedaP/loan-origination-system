package com.co.bank.credit.authserver;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

/**
 * Qué agrega este servidor a los tokens de acceso ({@code app.token.*}).
 *
 * @param audience    API para la que se emiten los tokens (claim {@code aud})
 * @param clientRoles roles de cada cliente registrado (claim {@code roles})
 */
@ConfigurationProperties("app.token")
public record TokenProperties(String audience, Map<String, List<String>> clientRoles) {

    public TokenProperties {
        clientRoles = clientRoles == null ? Map.of() : Map.copyOf(clientRoles);
    }

    public List<String> rolesOf(String clientId) {
        return clientRoles.getOrDefault(clientId, List.of());
    }
}
