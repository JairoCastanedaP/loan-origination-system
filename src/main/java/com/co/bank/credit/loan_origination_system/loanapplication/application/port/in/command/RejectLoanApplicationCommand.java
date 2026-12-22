package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.blankToNull;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonBlank;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

/**
 * @param reason motivo de la negación (RN-09); lo valida el dominio
 */
public record RejectLoanApplicationCommand(UUID loanApplicationId, String decidedBy, String reason) {

    public RejectLoanApplicationCommand {
        nonNull(loanApplicationId, "loanApplicationId");
        decidedBy = nonBlank(decidedBy, "decidedBy");
        reason = blankToNull(reason);
    }
}
