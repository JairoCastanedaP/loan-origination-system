package com.co.bank.credit.loan_origination_system.survey.application.port.out;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.survey.domain.Survey;

public interface SurveyCommandPort {

    /**
     * RN-13: una sola encuesta por solicitud.
     */
    boolean existsByLoanApplication(LoanApplicationId loanApplicationId);

    void save(Survey survey);
}
