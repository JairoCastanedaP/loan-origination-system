package com.co.bank.credit.loan_origination_system.loanapplication.application.port.out;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.StatusChangeView;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;

import java.util.List;

/**
 * Almacén del seguimiento de estados (RF-19).
 */
public interface StatusHistoryPort {

    void append(StatusChangeView change);

    /** Cambios de la solicitud en orden cronológico. */
    List<StatusChangeView> findByLoanApplication(LoanApplicationId loanApplicationId);
}
