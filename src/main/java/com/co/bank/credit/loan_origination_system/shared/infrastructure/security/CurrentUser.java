package com.co.bank.credit.loan_origination_system.shared.infrastructure.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Quién hace la petición actual, para los adaptadores de entrada.
 * <p>
 * El actor de una operación (quién aprobó, quién desembolsó) se toma siempre del token validado, nunca del cuerpo de
 * la petición: así nadie puede decidir "a nombre de" otra persona.
 */
@Component
public class CurrentUser {

    public String username() {
        return authentication().getName();
    }

    /** Roles de la API que tiene quien llama, sin el prefijo {@code ROLE_}. */
    public Set<String> roles() {
        return authentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority != null && authority.startsWith(Roles.PREFIX))
                .map(authority -> authority.substring(Roles.PREFIX.length()))
                .collect(Collectors.toUnmodifiableSet());
    }

    private static Authentication authentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user in the current request");
        }
        return authentication;
    }
}
