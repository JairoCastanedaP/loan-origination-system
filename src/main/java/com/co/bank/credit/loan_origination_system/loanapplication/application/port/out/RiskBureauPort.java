package com.co.bank.credit.loan_origination_system.loanapplication.application.port.out;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.CreditHistoryNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.RiskBureauUnavailableException;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditScore;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;

/**
 * RF-09: consulta el score del cliente en la central de riesgo.
 * Implementaciones: {@code SimulatedRiskBureauAdapter} (en proceso) y {@code RestRiskBureauAdapter} (HTTP con
 * reintentos y circuit breaker). Se elige con {@code app.risk-bureau.mode}.
 */
@FunctionalInterface
public interface RiskBureauPort {

    /**
     * @throws RiskBureauUnavailableException si la central no responde, responde con error o su circuit breaker
     *                                        está abierto
     * @throws CreditHistoryNotFoundException si la central no tiene historial para el documento
     */
    CreditScore consultScore(DocumentNumber document);
}
