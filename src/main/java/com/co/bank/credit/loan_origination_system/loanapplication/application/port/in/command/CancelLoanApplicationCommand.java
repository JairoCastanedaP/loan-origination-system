package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.blankToNull;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

/**
 * @param reason motivo de la cancelación; lo valida el dominio
 */
public record CancelLoanApplicationCommand(UUID loanApplicationId, String reason) {

    public CancelLoanApplicationCommand {
        nonNull(loanApplicationId, "loanApplicationId");
        reason = blankToNull(reason);
    }
}
