package com.co.bank.credit.loan_origination_system.loanapplication.application.port.out;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationView;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;

import java.util.List;
import java.util.Optional;

public interface LoanApplicationQueryPort {

    Optional<LoanApplicationView> findViewById(LoanApplicationId id);

    /** Todas las solicitudes, para las estadísticas (RF-22). */
    List<LoanApplicationView> findAllViews();
}
