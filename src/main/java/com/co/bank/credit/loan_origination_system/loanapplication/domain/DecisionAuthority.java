package com.co.bank.credit.loan_origination_system.loanapplication.domain;

/**
 * Atribución para decidir una solicitud (RN-07b): el analista decide las que están en estudio y el comité las que
 * superan la atribución del analista.
 */
public enum DecisionAuthority {
    ANALYST,
    COMMITTEE
}
