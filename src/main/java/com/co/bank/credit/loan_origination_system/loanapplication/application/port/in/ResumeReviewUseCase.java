package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ResumeReviewCommand;

/**
 * Retomar el estudio de una solicitud subsanada.
 */
@FunctionalInterface
public interface ResumeReviewUseCase {

    void resume(ResumeReviewCommand command);
}
