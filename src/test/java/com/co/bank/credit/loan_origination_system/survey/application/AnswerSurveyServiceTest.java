package com.co.bank.credit.loan_origination_system.survey.application;

import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.loanapplication.application.LoanApplicationTestContext;
import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.LoanApplicationNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.CancelLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.CancelLoanApplicationService;
import com.co.bank.credit.loan_origination_system.shared.application.exception.InvalidCommandException;
import com.co.bank.credit.loan_origination_system.shared.domain.exception.BusinessRuleException;
import com.co.bank.credit.loan_origination_system.shared.domain.exception.ValueObjectException;
import com.co.bank.credit.loan_origination_system.survey.application.exception.SurveyAlreadyAnsweredException;
import com.co.bank.credit.loan_origination_system.survey.application.port.in.command.AnswerSurveyCommand;
import com.co.bank.credit.loan_origination_system.survey.application.service.AnswerSurveyService;
import com.co.bank.credit.loan_origination_system.survey.domain.event.SurveyAnswered;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnswerSurveyServiceTest {

    private final LoanApplicationTestContext ctx = new LoanApplicationTestContext();
    private final InMemorySurveyStore surveys = new InMemorySurveyStore();
    private final AnswerSurveyService answer = new AnswerSurveyService(surveys, ctx.applications, ctx.events, ctx.clock);
    private final CustomerId laura = ctx.customer("1020304050", 720, "5000000");

    private UUID closedApplication() {
        UUID id = ctx.draft(laura, "10000000", 12);
        new CancelLoanApplicationService(ctx.applications, ctx.events, ctx.clock)
                .cancel(new CancelLoanApplicationCommand(id, "Encontré otra oferta"));
        return id;
    }

    @Test
    void answersTheSurveyOfAClosedApplication() {
        UUID applicationId = closedApplication();

        UUID surveyId = answer.answer(new AnswerSurveyCommand(applicationId, 4, "  Proceso claro  "));

        assertThat(surveys.all()).singleElement().satisfies(s -> {
            assertThat(s.getId().getValue()).isEqualTo(surveyId);
            assertThat(s.getCustomerId()).isEqualTo(laura);
            assertThat(s.getComment()).contains("Proceso claro");
        });
        assertThat(ctx.events.published(SurveyAnswered.class)).hasSize(1);
    }

    @Test
    void rn13OnlyOncePerApplication() {
        UUID applicationId = closedApplication();
        answer.answer(new AnswerSurveyCommand(applicationId, 5, null));

        assertThatThrownBy(() -> answer.answer(new AnswerSurveyCommand(applicationId, 1, "Cambié de opinión")))
                .isInstanceOf(SurveyAlreadyAnsweredException.class);
        assertThat(surveys.all()).hasSize(1);
    }

    @Test
    void rn13OnlyForClosedApplications() {
        UUID open = ctx.underReview(laura, "10000000", 12);

        assertThatThrownBy(() -> answer.answer(new AnswerSurveyCommand(open, 5, null)))
                .isInstanceOf(BusinessRuleException.class).extracting("ruleCode").isEqualTo("RN-13");
    }

    @Test
    void validatesRatingAndApplication() {
        UUID applicationId = closedApplication();

        assertThatThrownBy(() -> answer.answer(new AnswerSurveyCommand(applicationId, 6, null)))
                .isInstanceOf(ValueObjectException.class);
        assertThatThrownBy(() -> new AnswerSurveyCommand(applicationId, null, null))
                .isInstanceOf(InvalidCommandException.class);
        assertThatThrownBy(() -> answer.answer(new AnswerSurveyCommand(UUID.randomUUID(), 5, null)))
                .isInstanceOf(LoanApplicationNotFoundException.class);
    }
}
