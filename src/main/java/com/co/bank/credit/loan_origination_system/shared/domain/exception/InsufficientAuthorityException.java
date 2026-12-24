package com.co.bank.credit.loan_origination_system.shared.domain.exception;

/**
 * Quien intenta la operación no tiene la atribución de negocio para hacerla (por ejemplo, un analista que intenta
 * decidir una solicitud que está en comité). Los adaptadores de entrada la traducen a "prohibido" (HTTP 403).
 */
public class InsufficientAuthorityException extends BusinessRuleException {

    public InsufficientAuthorityException(String ruleCode, String message) {
        super(ruleCode, message);
    }
}
