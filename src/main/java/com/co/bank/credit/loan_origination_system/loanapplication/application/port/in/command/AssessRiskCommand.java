package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

public record AssessRiskCommand(UUID loanApplicationId) {

    public AssessRiskCommand {
        nonNull(loanApplicationId, "loanApplicationId");
    }
}
