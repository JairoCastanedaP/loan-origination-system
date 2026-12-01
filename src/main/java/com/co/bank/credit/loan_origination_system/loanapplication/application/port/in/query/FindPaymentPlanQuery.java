package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

public record FindPaymentPlanQuery(UUID loanApplicationId) {

    public FindPaymentPlanQuery {
        nonNull(loanApplicationId, "loanApplicationId");
    }
}
