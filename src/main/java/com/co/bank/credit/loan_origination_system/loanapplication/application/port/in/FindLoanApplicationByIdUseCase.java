package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindLoanApplicationByIdQuery;

/**
 * Consultar el detalle de una solicitud.
 */
@FunctionalInterface
public interface FindLoanApplicationByIdUseCase {

    LoanApplicationView findById(FindLoanApplicationByIdQuery query);
}
