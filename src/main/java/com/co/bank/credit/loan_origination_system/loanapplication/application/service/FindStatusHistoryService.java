package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.LoanApplicationNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.FindStatusHistoryUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.StatusChangeView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindStatusHistoryQuery;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationQueryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.StatusHistoryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;

import java.util.List;
import java.util.Objects;

public class FindStatusHistoryService implements FindStatusHistoryUseCase {

    private final StatusHistoryPort statusHistoryPort;
    private final LoanApplicationQueryPort loanApplicationQueryPort;

    public FindStatusHistoryService(StatusHistoryPort statusHistoryPort,
                                    LoanApplicationQueryPort loanApplicationQueryPort) {
        this.statusHistoryPort = Objects.requireNonNull(statusHistoryPort, "statusHistoryPort cannot be null");
        this.loanApplicationQueryPort = Objects.requireNonNull(loanApplicationQueryPort,
                "loanApplicationQueryPort cannot be null");
    }

    @Override
    public List<StatusChangeView> findHistory(FindStatusHistoryQuery query) {
        Objects.requireNonNull(query, "query cannot be null");
        LoanApplicationId id = LoanApplicationId.of(query.loanApplicationId());
        if (loanApplicationQueryPort.findViewById(id).isEmpty()) {
            throw new LoanApplicationNotFoundException(id);
        }
        return statusHistoryPort.findByLoanApplication(id);
    }
}
