package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RecordStatusChangeUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RecordStatusChangeCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.StatusChangeView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.StatusHistoryPort;

import java.util.Objects;

public class RecordStatusChangeService implements RecordStatusChangeUseCase {

    private final StatusHistoryPort statusHistoryPort;

    public RecordStatusChangeService(StatusHistoryPort statusHistoryPort) {
        this.statusHistoryPort = Objects.requireNonNull(statusHistoryPort, "statusHistoryPort cannot be null");
    }

    @Override
    public void record(RecordStatusChangeCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        statusHistoryPort.append(new StatusChangeView(command.loanApplicationId(), command.applicationNumber(),
                command.fromStatus(), command.toStatus(), command.occurredOn()));
    }
}
