package com.co.bank.credit.loan_origination_system.loanapplication.application.exception;

import com.co.bank.credit.loan_origination_system.shared.application.exception.ResourceNotFoundException;

/**
 * La central de riesgo no tiene historial crediticio para el documento del cliente. La API responde 404.
 */
public class CreditHistoryNotFoundException extends ResourceNotFoundException {

    public CreditHistoryNotFoundException(String documentNumber) {
        super("Credit history in the risk bureau for document", documentNumber);
    }
}
