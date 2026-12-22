package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.LoanApplicationNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.PaymentPlanNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.FindPaymentPlanUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.PaymentPlanView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindPaymentPlanQuery;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationQueryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;

import java.util.Objects;
import java.util.Optional;

public class FindPaymentPlanService implements FindPaymentPlanUseCase {

    private final LoanApplicationQueryPort loanApplicationQueryPort;

    public FindPaymentPlanService(LoanApplicationQueryPort loanApplicationQueryPort) {
        this.loanApplicationQueryPort = Objects.requireNonNull(loanApplicationQueryPort,
                "loanApplicationQueryPort cannot be null");
    }

    @Override
    public PaymentPlanView findPaymentPlan(FindPaymentPlanQuery query) {
        Objects.requireNonNull(query, "query cannot be null");
        LoanApplicationId id = LoanApplicationId.of(query.loanApplicationId());
        LoanApplicationView view = loanApplicationQueryPort.findViewById(id)
                .orElseThrow(() -> new LoanApplicationNotFoundException(id));
        return Optional.ofNullable(view.paymentPlan())
                .orElseThrow(() -> new PaymentPlanNotFoundException(id));
    }
}
