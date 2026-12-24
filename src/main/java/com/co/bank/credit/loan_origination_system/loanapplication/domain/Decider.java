package com.co.bank.credit.loan_origination_system.loanapplication.domain;

import java.util.EnumSet;
import java.util.Set;

import static com.co.bank.credit.loan_origination_system.shared.domain.utils.Validate.requireNonBlank;
import static com.co.bank.credit.loan_origination_system.shared.domain.utils.Validate.requireNonNull;

/**
 * Quién decide una solicitud y con qué atribuciones.
 * <p>
 * El dominio no sabe de tokens ni de roles técnicos: el adaptador de entrada traduce la identidad autenticada a un
 * {@code Decider}, y la regla de quién puede decidir qué (RN-07b) vive aquí, en el negocio.
 *
 * @param id          identificador de la persona (queda registrado en la decisión)
 * @param authorities atribuciones que tiene
 */
public record Decider(String id, Set<DecisionAuthority> authorities) {

    public Decider {
        id = requireNonBlank(id, "Decision maker cannot be null or blank");
        requireNonNull(authorities, "Decision authorities cannot be null");
        authorities = authorities.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(authorities));
    }

    public static Decider analyst(String id) {
        return new Decider(id, Set.of(DecisionAuthority.ANALYST));
    }

    public static Decider committee(String id) {
        return new Decider(id, Set.of(DecisionAuthority.COMMITTEE));
    }

    public boolean has(DecisionAuthority authority) {
        return authorities.contains(authority);
    }
}
