package com.co.bank.credit.loan_origination_system.loanapplication.application.exception;

import com.co.bank.credit.loan_origination_system.shared.application.exception.ServiceUnavailableException;

/**
 * La central de riesgo no respondió a tiempo, respondió con error o su circuit breaker está abierto.
 * La evaluación no se registra: la solicitud sigue en estudio y se puede volver a intentar más tarde.
 * La API responde 503 con el código {@value #CODE}.
 */
public class RiskBureauUnavailableException extends ServiceUnavailableException {

    public static final String CODE = "RISK_BUREAU_UNAVAILABLE";

    public RiskBureauUnavailableException(String message) {
        super(CODE, message);
    }
}
