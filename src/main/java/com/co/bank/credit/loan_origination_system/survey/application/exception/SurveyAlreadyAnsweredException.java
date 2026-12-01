package com.co.bank.credit.loan_origination_system.survey.application.exception;

import com.co.bank.credit.loan_origination_system.shared.application.exception.ResourceAlreadyExistsException;

public class SurveyAlreadyAnsweredException extends ResourceAlreadyExistsException {

    public SurveyAlreadyAnsweredException(Object loanApplicationId) {
        super("Survey for loan application", loanApplicationId);
    }
}
