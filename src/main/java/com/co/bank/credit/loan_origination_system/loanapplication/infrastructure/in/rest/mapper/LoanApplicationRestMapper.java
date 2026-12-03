package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.mapper;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationReference;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.PaymentPlanView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.RiskAssessmentView;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationCreatedResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationResponse.DecisionResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationResponse.DisbursementResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationResponse.ObservationResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationResponse.RequirementResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.PaymentPlanResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.PaymentPlanResponse.InstallmentResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.RiskAssessmentResponse;

/**
 * Convierte las vistas de la aplicación en DTOs de la API. Los Commands se arman en el controlador
 * porque casi todos combinan el id de la ruta con el cuerpo.
 */
public final class LoanApplicationRestMapper {

    private LoanApplicationRestMapper() {
    }

    public static LoanApplicationCreatedResponse toResponse(LoanApplicationReference reference) {
        return new LoanApplicationCreatedResponse(reference.id(), reference.applicationNumber());
    }

    public static RiskAssessmentResponse toResponse(RiskAssessmentView v) {
        return v == null ? null : new RiskAssessmentResponse(v.score(), v.monthlyInstallment(), v.monthlyIncome(),
                v.paymentCapacityRatio(), v.recommendation(), v.reasons(), v.assessedAt());
    }

    public static PaymentPlanResponse toResponse(PaymentPlanView v) {
        return v == null ? null : new PaymentPlanResponse(v.monthlyInstallment(), v.totalPayment(), v.totalInterest(),
                v.installments().stream().map(i -> new InstallmentResponse(i.number(), i.dueDate(), i.payment(),
                        i.principal(), i.interest(), i.balance())).toList());
    }

    public static LoanApplicationResponse toResponse(LoanApplicationView v) {
        return new LoanApplicationResponse(
                v.id(), v.applicationNumber(), v.customerId(), v.creditProductId(), v.requestedAmount(),
                v.termMonths(), v.annualInterestRate(), v.studyFee(), v.status(), v.statusDescription(),
                v.requirements().stream()
                        .map(r -> new RequirementResponse(r.type(), r.documentReference(), r.submittedAt())).toList(),
                v.missingRequirements(),
                v.studyFeePaid(),
                v.observations().stream().map(o -> new ObservationResponse(o.id(), o.description(), o.createdAt(),
                        o.dueAt(), o.resolvedAt())).toList(),
                toResponse(v.riskAssessment()),
                v.decision() == null ? null : new DecisionResponse(v.decision().approved(), v.decision().decidedBy(),
                        v.decision().byCommittee(), v.decision().followsRecommendation(),
                        v.decision().justification(), v.decision().decidedAt()),
                toResponse(v.paymentPlan()),
                v.disbursement() == null ? null : new DisbursementResponse(v.disbursement().amount(),
                        v.disbursement().disbursedBy(), v.disbursement().disbursedAt()),
                v.cancellationReason(),
                v.createdAt(),
                v.updatedAt());
    }
}
