package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

public record FindLoanApplicationByIdQuery(UUID loanApplicationId) {

    public FindLoanApplicationByIdQuery {
        nonNull(loanApplicationId, "loanApplicationId");
    }
}
