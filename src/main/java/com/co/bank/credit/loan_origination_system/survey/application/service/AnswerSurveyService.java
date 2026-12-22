package com.co.bank.credit.loan_origination_system.survey.application.service;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.LoanApplicationNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;
import com.co.bank.credit.loan_origination_system.survey.application.exception.SurveyAlreadyAnsweredException;
import com.co.bank.credit.loan_origination_system.survey.application.port.in.AnswerSurveyUseCase;
import com.co.bank.credit.loan_origination_system.survey.application.port.in.command.AnswerSurveyCommand;
import com.co.bank.credit.loan_origination_system.survey.application.port.out.SurveyCommandPort;
import com.co.bank.credit.loan_origination_system.survey.domain.Rating;
import com.co.bank.credit.loan_origination_system.survey.domain.Survey;
import com.co.bank.credit.loan_origination_system.survey.domain.SurveyId;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;

/**
 * RN-13: la encuesta se registra una sola vez y solo cuando la solicitud ya terminó.
 */
public class AnswerSurveyService implements AnswerSurveyUseCase {

    private final SurveyCommandPort surveyCommandPort;
    private final LoanApplicationCommandPort loanApplicationCommandPort;
    private final PublishDomainEventsPort publishDomainEventsPort;
    private final Clock clock;

    public AnswerSurveyService(SurveyCommandPort surveyCommandPort,
                               LoanApplicationCommandPort loanApplicationCommandPort,
                               PublishDomainEventsPort publishDomainEventsPort, Clock clock) {
        this.surveyCommandPort = Objects.requireNonNull(surveyCommandPort, "surveyCommandPort cannot be null");
        this.loanApplicationCommandPort = Objects.requireNonNull(loanApplicationCommandPort,
                "loanApplicationCommandPort cannot be null");
        this.publishDomainEventsPort = Objects.requireNonNull(publishDomainEventsPort,
                "publishDomainEventsPort cannot be null");
        this.clock = Objects.requireNonNull(clock, "clock cannot be null");
    }

    @Override
    public UUID answer(AnswerSurveyCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplicationId applicationId = LoanApplicationId.of(command.loanApplicationId());
        LoanApplication application = loanApplicationCommandPort.findById(applicationId)
                .orElseThrow(() -> new LoanApplicationNotFoundException(applicationId));
        if (surveyCommandPort.existsByLoanApplication(applicationId)) {
            throw new SurveyAlreadyAnsweredException(applicationId);
        }

        Survey survey = Survey.answer(SurveyId.generate(), applicationId, application.getCustomerId(),
                application.getStatus(), Rating.of(command.rating()), command.comment(), clock.instant());

        surveyCommandPort.save(survey);
        publishDomainEventsPort.publishAll(survey.pullDomainEvents());
        return survey.getId().getValue();
    }
}
