package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command;

import java.time.Instant;
import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonBlank;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

public record RecordStatusChangeCommand(UUID loanApplicationId, String applicationNumber, String fromStatus,
                                        String toStatus, Instant occurredOn) {

    public RecordStatusChangeCommand {
        nonNull(loanApplicationId, "loanApplicationId");
        applicationNumber = nonBlank(applicationNumber, "applicationNumber");
        fromStatus = nonBlank(fromStatus, "fromStatus");
        toStatus = nonBlank(toStatus, "toStatus");
        nonNull(occurredOn, "occurredOn");
    }
}
