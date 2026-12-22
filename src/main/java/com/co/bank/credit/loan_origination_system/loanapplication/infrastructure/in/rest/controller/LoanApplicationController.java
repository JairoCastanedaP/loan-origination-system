package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.ApprovalRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.AttachRequirementRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.CancellationRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.CreateLoanApplicationRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.DisbursementRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.ObservationRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.RejectionRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.StudyFeePaymentRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.ExpirationResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationCreatedResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.PaymentPlanResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.RiskAssessmentResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.StatusChangeResponse;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

/**
 * Contrato REST de la solicitud de crédito. Cada acción del flujo es un POST sobre un subrecurso
 * de la solicitud; las acciones responden 204 y el estado se consulta con GET.
 */
@Tag(name = "Solicitudes de crédito", description = "Radicación, estudio, decisión, desembolso y consultas")
public interface LoanApplicationController {

    @Operation(summary = "Crear solicitud en borrador",
            description = "RF-04 y RF-05. Valida cliente, producto activo, monto y plazo (RN-01) y una sola solicitud "
            + "abierta por producto (RN-12).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Solicitud creada en DRAFT"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cliente o producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<LoanApplicationCreatedResponse>> create(
            @Valid @RequestBody CreateLoanApplicationRequest request,
            @Parameter(hidden = true) HttpServletRequest httpRequest);

    @Operation(summary = "Consultar solicitud",
            description = "Detalle con requisitos, observaciones, evaluación, decisión, plan de pagos y desembolso.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Solicitud encontrada"),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<LoanApplicationResponse>> findById(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id);

    @Operation(summary = "Consultar plan de pagos",
            description = "RF-16. Disponible desde la aprobación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plan de pagos"),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada o todavía sin plan de pagos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(value = "/{id}/payment-plan", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<PaymentPlanResponse>> findPaymentPlan(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id);

    @Operation(summary = "Cargar requisito",
            description = "RF-06. Solo en DRAFT u OBSERVED y para requisitos que exige el producto (RN-02).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Requisito cargado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/requirements", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> attachRequirement(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody AttachRequirementRequest request);

    @Operation(summary = "Radicar solicitud",
            description = "RF-07. Exige todos los requisitos obligatorios (RN-02). Pasa a SUBMITTED.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Solicitud radicada"),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/submission")
    ResponseEntity<Void> submit(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id);

    @Operation(summary = "Registrar pago del estudio",
            description = "RF-08. El valor debe ser igual a la tarifa (RN-03). Pasa a UNDER_REVIEW.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pago registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/study-fee-payment", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> registerStudyFeePayment(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody StudyFeePaymentRequest request);

    @Operation(summary = "Evaluar riesgo",
            description = "RF-09, RF-10 y RF-10a. Consulta el score, calcula la cuota y la capacidad de pago y emite "
            + "la recomendación (RN-05, RN-06).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Evaluación y recomendación"),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/risk-assessment", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<RiskAssessmentResponse>> assessRisk(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id);

    @Operation(summary = "Registrar observación",
            description = "RF-11. Pasa a OBSERVED; el cliente tiene el plazo de RN-08 para subsanar.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Observación registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/observations", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> observe(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody ObservationRequest request);

    @Operation(summary = "Subsanar observaciones",
            description = "RF-12. Dentro del plazo (RN-08). Pasa a REMEDIATED.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Observaciones subsanadas"),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/remediation")
    ResponseEntity<Void> remediate(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id);

    @Operation(summary = "Reanudar estudio",
            description = "Vuelve a UNDER_REVIEW y descarta la evaluación anterior.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Estudio reanudado"),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/review-resumption")
    ResponseEntity<Void> resumeReview(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id);

    @Operation(summary = "Escalar al comité",
            description = "RF-14. Solo si el monto supera el umbral (RN-07).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Solicitud en comité"),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/committee-escalation")
    ResponseEntity<Void> escalateToCommittee(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id);

    @Operation(summary = "Aprobar solicitud",
            description = "RF-15 y RF-16. Exige evaluación; justificación si se aparta de la recomendación (RN-09a). "
                    + "Genera el plan de pagos.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Solicitud aprobada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/approval", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> approve(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody ApprovalRequest request);

    @Operation(summary = "Negar solicitud",
            description = "RF-15. Exige evaluación y motivo (RN-09).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Solicitud negada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/rejection", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> reject(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody RejectionRequest request);

    @Operation(summary = "Registrar desembolso",
            description = "RF-17. Solo solicitudes aprobadas, por el monto aprobado (RN-10).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Desembolso registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/disbursement", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> disburse(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody DisbursementRequest request);

    @Operation(summary = "Cancelar solicitud",
            description = "RF-18. Solo en DRAFT o SUBMITTED (RN-11).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Solicitud cancelada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Regla de negocio incumplida (el campo code indica cuál)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/cancellation", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> cancel(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id,
            @Valid @RequestBody CancellationRequest request);

    @Operation(summary = "Vencer solicitudes sin subsanar",
            description = "RF-13 (RN-08). Lo ejecutará un job programado en la fase 07; se expone para pruebas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cantidad de solicitudes vencidas")
    })
    @PostMapping(value = "/expirations", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<ExpirationResponse>> expireOverdue();

    @Operation(summary = "Consultar seguimiento",
            description = "RF-19. Historial de cambios de estado de la solicitud en orden cronológico.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial de estados"),
            @ApiResponse(responseCode = "404", description = "Solicitud no encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(value = "/{id}/status-history", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<List<StatusChangeResponse>>> findStatusHistory(
            @Parameter(description = "Id de la solicitud", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id);
}
