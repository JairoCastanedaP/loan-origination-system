package com.co.bank.credit.loan_origination_system.survey.application.port.in.command;

import java.util.UUID;

import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.blankToNull;
import static com.co.bank.credit.loan_origination_system.shared.application.validation.Require.nonNull;

public record AnswerSurveyCommand(UUID loanApplicationId, Integer rating, String comment) {

    public AnswerSurveyCommand {
        nonNull(loanApplicationId, "loanApplicationId");
        nonNull(rating, "rating");
        comment = blankToNull(comment);
    }
}
