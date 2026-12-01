package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.LoanApplicationNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.FindLoanApplicationByIdUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindLoanApplicationByIdQuery;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationQueryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;

import java.util.Objects;

public class FindLoanApplicationByIdService implements FindLoanApplicationByIdUseCase {

    private final LoanApplicationQueryPort loanApplicationQueryPort;

    public FindLoanApplicationByIdService(LoanApplicationQueryPort loanApplicationQueryPort) {
        this.loanApplicationQueryPort = Objects.requireNonNull(loanApplicationQueryPort,
                "loanApplicationQueryPort cannot be null");
    }

    @Override
    public LoanApplicationView findById(FindLoanApplicationByIdQuery query) {
        Objects.requireNonNull(query, "query cannot be null");
        LoanApplicationId id = LoanApplicationId.of(query.loanApplicationId());
        return loanApplicationQueryPort.findViewById(id)
                .orElseThrow(() -> new LoanApplicationNotFoundException(id));
    }
}
