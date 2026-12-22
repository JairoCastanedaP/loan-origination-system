package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.blankToNull;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonBlank;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

/**
 * @param justification obligatoria solo si se aparta de la recomendación (RN-09a); la valida el dominio
 */
public record ApproveLoanApplicationCommand(UUID loanApplicationId, String decidedBy, String justification) {

    public ApproveLoanApplicationCommand {
        nonNull(loanApplicationId, "loanApplicationId");
        decidedBy = nonBlank(decidedBy, "decidedBy");
        justification = blankToNull(justification);
    }
}
