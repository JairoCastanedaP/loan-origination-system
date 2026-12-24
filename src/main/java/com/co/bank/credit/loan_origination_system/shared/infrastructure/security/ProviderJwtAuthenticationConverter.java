package com.co.bank.credit.loan_origination_system.shared.infrastructure.security;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Traduce un JWT de un proveedor concreto a la identidad que entiende la aplicación: un nombre y unas autoridades
 * {@code ROLE_*}.
 * <p>
 * Es un adaptador en el sentido hexagonal: cada proveedor guarda los roles en un lugar distinto del token, y esta
 * clase los normaliza. Solo se aceptan los roles de la API; cualquier otro rol del proveedor (por ejemplo
 * {@code offline_access} de Keycloak) se ignora.
 */
public class ProviderJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final Set<String> API_ROLES = Set.of(Roles.CUSTOMER, Roles.ANALYST, Roles.COMMITTEE, Roles.ADMIN);

    private final String providerName;
    private final String[] rolesPath;
    private final String usernameClaim;

    public ProviderJwtAuthenticationConverter(String providerName, SecurityProperties.Provider provider) {
        this.providerName = Objects.requireNonNull(providerName);
        this.rolesPath = provider.rolesClaim().split("\\.");
        this.usernameClaim = provider.usernameClaim();
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        List<GrantedAuthority> authorities = roles(jwt).stream()
                .map(role -> role.toUpperCase(Locale.ROOT))
                .filter(API_ROLES::contains)
                .distinct()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(Roles.PREFIX + role))
                .toList();
        String username = jwt.hasClaim(usernameClaim) ? jwt.getClaimAsString(usernameClaim) : jwt.getSubject();
        return new JwtAuthenticationToken(jwt, authorities, username);
    }

    public String providerName() {
        return providerName;
    }

    private Collection<String> roles(Jwt jwt) {
        Object current = jwt.getClaims();
        for (String key : rolesPath) {
            if (!(current instanceof Map<?, ?> map)) {
                return List.of();
            }
            current = map.get(key);
        }
        if (current instanceof Collection<?> values) {
            return values.stream().filter(String.class::isInstance).map(String.class::cast).toList();
        }
        return current instanceof String value ? List.of(value.split(" ")) : List.of();
    }
}
