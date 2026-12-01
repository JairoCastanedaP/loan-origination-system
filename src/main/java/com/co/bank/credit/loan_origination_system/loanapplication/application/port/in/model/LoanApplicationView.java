package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model;

import com.co.bank.credit.loan_origination_system.creditproduct.domain.RequirementType;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Decision;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Disbursement;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Observation;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.SubmittedRequirement;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Detalle de una solicitud para consulta. Las partes que aún no existen (evaluación, decisión,
 * plan de pagos, desembolso) vienen en {@code null}.
 */
public record LoanApplicationView(
        UUID id,
        String applicationNumber,
        UUID customerId,
        UUID creditProductId,
        BigDecimal requestedAmount,
        int termMonths,
        BigDecimal annualInterestRate,
        BigDecimal studyFee,
        String status,
        String statusDescription,
        List<RequirementView> requirements,
        List<String> missingRequirements,
        boolean studyFeePaid,
        List<ObservationView> observations,
        RiskAssessmentView riskAssessment,
        DecisionView decision,
        PaymentPlanView paymentPlan,
        DisbursementView disbursement,
        String cancellationReason,
        Instant createdAt,
        Instant updatedAt) {

    public record RequirementView(String type, String documentReference, Instant submittedAt) {
        static RequirementView from(SubmittedRequirement r) {
            return new RequirementView(r.type().name(), r.documentReference(), r.submittedAt());
        }
    }

    public record ObservationView(UUID id, String description, Instant createdAt, Instant dueAt,
                                  Instant resolvedAt) {
        static ObservationView from(Observation o) {
            return new ObservationView(o.getId(), o.getDescription(), o.getCreatedAt(), o.getDueAt(),
                    o.getResolvedAt());
        }
    }

    public record DecisionView(boolean approved, String decidedBy, boolean byCommittee,
                               boolean followsRecommendation, String justification, Instant decidedAt) {
        static DecisionView from(Decision d) {
            return new DecisionView(d.approved(), d.decidedBy(), d.byCommittee(), d.followsRecommendation(),
                    d.justification(), d.decidedAt());
        }
    }

    public record DisbursementView(BigDecimal amount, String disbursedBy, Instant disbursedAt) {
        static DisbursementView from(Disbursement d) {
            return new DisbursementView(d.amount().getAmount(), d.disbursedBy(), d.disbursedAt());
        }
    }

    public static LoanApplicationView from(LoanApplication a) {
        return new LoanApplicationView(
                a.getId().getValue(),
                a.getNumber().getValue(),
                a.getCustomerId().getValue(),
                a.getProductId().getValue(),
                a.getRequestedAmount().getAmount(),
                a.getTerm().getMonths(),
                a.getInterestRate().getAnnualPercentage(),
                a.getStudyFee().getAmount(),
                a.getStatus().name(),
                a.getStatus().getDescription(),
                a.getRequirements().stream().map(RequirementView::from).toList(),
                a.missingRequirements().stream().map(RequirementType::name).toList(),
                a.getStudyFeePayment().isPresent(),
                a.getObservations().stream().map(ObservationView::from).toList(),
                a.getRiskAssessment().map(RiskAssessmentView::from).orElse(null),
                a.getDecision().map(DecisionView::from).orElse(null),
                a.getPaymentPlan().map(PaymentPlanView::from).orElse(null),
                a.getDisbursement().map(DisbursementView::from).orElse(null),
                a.getCancellationReason().orElse(null),
                a.getCreatedAt(),
                a.getUpdatedAt());
    }
}
