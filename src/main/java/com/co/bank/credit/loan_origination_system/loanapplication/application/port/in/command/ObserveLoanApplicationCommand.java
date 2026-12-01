package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonBlank;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

public record ObserveLoanApplicationCommand(UUID loanApplicationId, String description) {

    public ObserveLoanApplicationCommand {
        nonNull(loanApplicationId, "loanApplicationId");
        description = nonBlank(description, "description");
    }
}
