package com.co.bank.credit.loan_origination_system.survey.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.survey.application.port.out.SurveyCommandPort;
import com.co.bank.credit.loan_origination_system.survey.domain.Survey;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador temporal en memoria. En la fase 06 lo reemplaza el adaptador JPA con PostgreSQL.
 */
@Component
public class InMemorySurveyAdapter implements SurveyCommandPort {

    private final Map<LoanApplicationId, Survey> surveysByApplication = new ConcurrentHashMap<>();

    @Override
    public boolean existsByLoanApplication(LoanApplicationId loanApplicationId) {
        return surveysByApplication.containsKey(loanApplicationId);
    }

    @Override
    public void save(Survey survey) {
        surveysByApplication.put(survey.getLoanApplicationId(), survey);
    }
}
