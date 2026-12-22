package com.co.bank.credit.loan_origination_system.notification.application.port.in.query;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

public record FindNotificationsQuery(UUID loanApplicationId) {

    public FindNotificationsQuery {
        nonNull(loanApplicationId, "loanApplicationId");
    }
}
