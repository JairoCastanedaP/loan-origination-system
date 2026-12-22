package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Detalle de la solicitud. Las partes que aún no existen (evaluación, decisión, plan, desembolso) se omiten.
 */
@Schema(name = "LoanApplicationResponse", description = "Detalle de una solicitud de crédito")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoanApplicationResponse(
        UUID id,
        @Schema(example = "LOS-2026-000001") String applicationNumber,
        UUID customerId,
        UUID creditProductId,
        @Schema(example = "10000000.00") BigDecimal requestedAmount,
        @Schema(example = "24") int termMonths,
        @Schema(example = "24.0000") BigDecimal annualInterestRate,
        @Schema(example = "80000.00") BigDecimal studyFee,
        @Schema(example = "UNDER_REVIEW") String status,
        @Schema(example = "En estudio por el analista") String statusDescription,
        List<RequirementResponse> requirements,
        List<String> missingRequirements,
        boolean studyFeePaid,
        List<ObservationResponse> observations,
        RiskAssessmentResponse riskAssessment,
        DecisionResponse decision,
        PaymentPlanResponse paymentPlan,
        DisbursementResponse disbursement,
        String cancellationReason,
        Instant createdAt,
        Instant updatedAt) {

    @Schema(name = "RequirementResponse")
    public record RequirementResponse(String type, String documentReference, Instant submittedAt) {
    }

    @Schema(name = "ObservationResponse")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ObservationResponse(UUID id, String description, Instant createdAt, Instant dueAt,
                                      Instant resolvedAt) {
    }

    @Schema(name = "DecisionResponse")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record DecisionResponse(boolean approved, String decidedBy, boolean byCommittee,
                                   boolean followsRecommendation, String justification, Instant decidedAt) {
    }

    @Schema(name = "DisbursementResponse")
    public record DisbursementResponse(BigDecimal amount, String disbursedBy, Instant disbursedAt) {
    }
}
