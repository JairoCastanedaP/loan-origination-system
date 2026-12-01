package com.co.bank.credit.loan_origination_system.survey.application.port.in;

import com.co.bank.credit.loan_origination_system.survey.application.port.in.command.AnswerSurveyCommand;

import java.util.UUID;

/**
 * RF-21: registrar la encuesta de satisfacción de una solicitud cerrada.
 */
@FunctionalInterface
public interface AnswerSurveyUseCase {

    UUID answer(AnswerSurveyCommand command);
}
