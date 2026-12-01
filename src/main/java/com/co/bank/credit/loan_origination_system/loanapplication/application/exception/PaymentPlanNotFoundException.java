package com.co.bank.credit.loan_origination_system.loanapplication.application.exception;

import com.co.bank.credit.loan_origination_system.shared.application.exception.ResourceNotFoundException;

/**
 * La solicitud existe pero todavía no tiene plan de pagos (solo se genera al aprobarla).
 */
public class PaymentPlanNotFoundException extends ResourceNotFoundException {

    public PaymentPlanNotFoundException(Object loanApplicationId) {
        super("Payment plan for loan application", loanApplicationId);
    }
}
