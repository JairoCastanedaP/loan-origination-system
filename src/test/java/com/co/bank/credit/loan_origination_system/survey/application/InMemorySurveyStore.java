package com.co.bank.credit.loan_origination_system.survey.application;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.survey.application.port.out.SurveyCommandPort;
import com.co.bank.credit.loan_origination_system.survey.domain.Survey;

import java.util.ArrayList;
import java.util.List;

public class InMemorySurveyStore implements SurveyCommandPort {

    private final List<Survey> surveys = new ArrayList<>();

    @Override
    public boolean existsByLoanApplication(LoanApplicationId loanApplicationId) {
        return surveys.stream().anyMatch(s -> s.getLoanApplicationId().equals(loanApplicationId));
    }

    @Override
    public void save(Survey survey) {
        surveys.add(survey);
    }

    public List<Survey> all() {
        return List.copyOf(surveys);
    }
}
