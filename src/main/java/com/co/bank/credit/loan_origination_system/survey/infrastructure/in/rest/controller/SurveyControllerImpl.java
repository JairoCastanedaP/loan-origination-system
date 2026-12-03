package com.co.bank.credit.loan_origination_system.survey.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.ApiPaths;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.IdResponse;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.controller.GenericController;
import com.co.bank.credit.loan_origination_system.survey.application.port.in.AnswerSurveyUseCase;
import com.co.bank.credit.loan_origination_system.survey.application.port.in.command.AnswerSurveyCommand;
import com.co.bank.credit.loan_origination_system.survey.infrastructure.in.rest.dto.request.AnswerSurveyRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.SURVEYS)
public class SurveyControllerImpl extends GenericController implements SurveyController {

    private final AnswerSurveyUseCase answerSurveyUseCase;

    public SurveyControllerImpl(AnswerSurveyUseCase answerSurveyUseCase) {
        this.answerSurveyUseCase = answerSurveyUseCase;
    }

    @Override
    public ResponseEntity<Response<IdResponse>> answer(AnswerSurveyRequest request) {
        UUID id = answerSurveyUseCase.answer(
                new AnswerSurveyCommand(request.loanApplicationId(), request.rating(), request.comment()));
        return created(new IdResponse(id));
    }
}
