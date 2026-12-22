package com.co.bank.credit.loan_origination_system.survey.infrastructure.config;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;
import com.co.bank.credit.loan_origination_system.survey.application.port.in.AnswerSurveyUseCase;
import com.co.bank.credit.loan_origination_system.survey.application.port.out.SurveyCommandPort;
import com.co.bank.credit.loan_origination_system.survey.application.service.AnswerSurveyService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class SurveyConfig {

    @Bean
    AnswerSurveyUseCase answerSurveyUseCase(SurveyCommandPort surveyCommandPort,
                                            LoanApplicationCommandPort loanApplicationCommandPort,
                                            PublishDomainEventsPort events, Clock clock) {
        return new AnswerSurveyService(surveyCommandPort, loanApplicationCommandPort, events, clock);
    }
}
