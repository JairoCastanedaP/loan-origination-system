package com.co.bank.credit.loan_origination_system.survey.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.IdResponse;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.exception.ErrorResponse;
import com.co.bank.credit.loan_origination_system.survey.infrastructure.in.rest.dto.request.AnswerSurveyRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Encuestas", description = "Encuesta de satisfacción al cerrar el trámite")
public interface SurveyController {

    @Operation(summary = "Responder encuesta",
            description = "RF-21. Una sola vez por solicitud y solo si la solicitud ya terminó (RN-13).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Encuesta registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "La solicitud ya tiene encuesta",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "La solicitud todavía no ha terminado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<IdResponse>> answer(@Valid @RequestBody AnswerSurveyRequest request);
}
