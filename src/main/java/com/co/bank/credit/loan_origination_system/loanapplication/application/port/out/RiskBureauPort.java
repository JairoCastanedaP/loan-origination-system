package com.co.bank.credit.loan_origination_system.loanapplication.application.port.out;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditScore;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;

/**
 * RF-09: consulta el score del cliente en la central de riesgo.
 * En la fase 07 lo implementa un cliente REST contra una central simulada.
 */
@FunctionalInterface
public interface RiskBureauPort {

    CreditScore consultScore(DocumentNumber document);
}
