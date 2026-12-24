package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.DecisionAuthority;

import java.util.Set;
import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.blankToNull;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonBlank;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

/**
 * @param decidedBy   quién decide, tomado de la identidad autenticada (no del cuerpo de la petición)
 * @param authorities atribuciones de quien decide; el dominio verifica que alcancen (RN-07b)
 * @param justification obligatoria solo si se aparta de la recomendación (RN-09a); la valida el dominio
 */
public record ApproveLoanApplicationCommand(UUID loanApplicationId, String decidedBy, Set<DecisionAuthority> authorities,
                                            String justification) {

    public ApproveLoanApplicationCommand {
        nonNull(loanApplicationId, "loanApplicationId");
        decidedBy = nonBlank(decidedBy, "decidedBy");
        authorities = authorities == null ? Set.of() : Set.copyOf(authorities);
        justification = blankToNull(justification);
    }
}
