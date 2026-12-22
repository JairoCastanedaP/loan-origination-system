package com.co.bank.credit.loan_origination_system.survey.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.survey.application.port.out.SurveyCommandPort;
import com.co.bank.credit.loan_origination_system.survey.domain.Survey;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador en memoria (perfil {@code memory}), para ejecutar sin base de datos. En el perfil
 * {@code postgres} o {@code mysql} se usa el adaptador JPA.
 */
@Component
@Profile("memory")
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
