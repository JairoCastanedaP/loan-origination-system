package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.AssessRiskCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.RiskAssessmentView;

/**
 * RF-09, RF-10 y RF-10a: consultar el score, calcular la cuota y emitir la recomendación.
 */
@FunctionalInterface
public interface AssessRiskUseCase {

    RiskAssessmentView assess(AssessRiskCommand command);
}
