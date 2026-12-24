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
 * @param reason motivo de la negación (RN-09); lo valida el dominio
 */
public record RejectLoanApplicationCommand(UUID loanApplicationId, String decidedBy, Set<DecisionAuthority> authorities,
                                            String reason) {

    public RejectLoanApplicationCommand {
        nonNull(loanApplicationId, "loanApplicationId");
        decidedBy = nonBlank(decidedBy, "decidedBy");
        authorities = authorities == null ? Set.of() : Set.copyOf(authorities);
        reason = blankToNull(reason);
    }
}
