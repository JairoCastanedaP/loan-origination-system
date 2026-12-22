package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductId;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.InterestRate;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.RequirementType;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.Term;
import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.ApplicationNumber;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditScore;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Decision;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Disbursement;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationStatus;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Observation;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.Recommendation;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.RecommendationReason;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.RiskAssessment;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.StudyFeePayment;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.SubmittedRequirement;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.amortization.Installment;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.amortization.PaymentPlan;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

final class LoanApplicationJpaMapper {

    private LoanApplicationJpaMapper() {
    }

    static LoanApplicationJpaEntity toEntity(LoanApplication a) {
        LoanApplicationJpaEntity e = new LoanApplicationJpaEntity();
        e.id = a.getId().getValue();
        e.applicationNumber = a.getNumber().getValue();
        e.customerId = a.getCustomerId().getValue();
        e.creditProductId = a.getProductId().getValue();
        e.requestedAmount = a.getRequestedAmount().getAmount();
        e.termMonths = a.getTerm().getMonths();
        e.annualInterestRate = a.getInterestRate().getAnnualPercentage();
        e.studyFee = a.getStudyFee().getAmount();
        e.status = a.getStatus().name();
        e.requiredRequirements = a.getRequiredRequirements().stream().map(RequirementType::name)
                .collect(Collectors.toCollection(HashSet::new));
        e.requirements = a.getRequirements().stream()
                .map(r -> new SubmittedRequirementJpa(r.type().name(), r.documentReference(), r.submittedAt()))
                .collect(Collectors.toCollection(java.util.ArrayList::new));
        e.observations = a.getObservations().stream()
                .map(o -> new ObservationJpa(o.getId(), o.getDescription(), o.getCreatedAt(), o.getDueAt(),
                        o.getResolvedAt()))
                .collect(Collectors.toCollection(java.util.ArrayList::new));
        a.getStudyFeePayment().ifPresent(p -> {
            e.paymentAmount = p.amount().getAmount();
            e.paymentReference = p.paymentReference();
            e.paidAt = p.paidAt();
        });
        a.getRiskAssessment().ifPresent(r -> {
            e.riskScore = r.score().getValue();
            e.riskMonthlyInstallment = r.monthlyInstallment().getAmount();
            e.riskMonthlyIncome = r.monthlyIncome().getAmount();
            e.riskPaymentCapacityRatio = r.paymentCapacityRatio();
            e.riskRecommendation = r.recommendation().name();
            e.riskReasons = r.reasons().stream().map(Enum::name).collect(Collectors.joining(","));
            e.riskAssessedAt = r.assessedAt();
        });
        a.getDecision().ifPresent(d -> {
            e.decisionApproved = d.approved();
            e.decidedBy = d.decidedBy();
            e.decisionByCommittee = d.byCommittee();
            e.decisionFollowsRecommendation = d.followsRecommendation();
            e.decisionJustification = d.justification();
            e.decidedAt = d.decidedAt();
        });
        a.getPaymentPlan().ifPresent(plan -> e.installments = plan.getInstallments().stream()
                .map(i -> new InstallmentJpa(i.number(), i.dueDate(), i.payment().getAmount(),
                        i.principal().getAmount(), i.interest().getAmount(), i.balance().getAmount()))
                .collect(Collectors.toCollection(java.util.ArrayList::new)));
        a.getDisbursement().ifPresent(d -> {
            e.disbursedAmount = d.amount().getAmount();
            e.disbursedBy = d.disbursedBy();
            e.disbursedAt = d.disbursedAt();
        });
        e.cancellationReason = a.getCancellationReason().orElse(null);
        e.createdAt = a.getCreatedAt();
        e.updatedAt = a.getUpdatedAt();
        return e;
    }

    static LoanApplication toDomain(LoanApplicationJpaEntity e) {
        StudyFeePayment payment = e.paidAt == null ? null
                : new StudyFeePayment(Money.of(e.paymentAmount), e.paymentReference, e.paidAt);
        RiskAssessment assessment = e.riskAssessedAt == null ? null
                : new RiskAssessment(CreditScore.of(e.riskScore), Money.of(e.riskMonthlyInstallment),
                Money.of(e.riskMonthlyIncome), e.riskPaymentCapacityRatio,
                Recommendation.valueOf(e.riskRecommendation), reasons(e.riskReasons), e.riskAssessedAt);
        Decision decision = e.decidedAt == null ? null
                : new Decision(e.decisionApproved, e.decidedBy, e.decisionByCommittee,
                e.decisionFollowsRecommendation, e.decisionJustification, e.decidedAt);
        PaymentPlan plan = e.installments.isEmpty() ? null
                : PaymentPlan.of(e.installments.stream()
                .map(i -> new Installment(i.number, i.dueDate, Money.of(i.payment), Money.of(i.principal),
                        Money.of(i.interest), Money.of(i.balance)))
                .toList());
        Disbursement disbursement = e.disbursedAt == null ? null
                : new Disbursement(Money.of(e.disbursedAmount), e.disbursedBy, e.disbursedAt);

        return LoanApplication.reconstitute(
                LoanApplicationId.of(e.id),
                ApplicationNumber.of(e.applicationNumber),
                CustomerId.of(e.customerId),
                CreditProductId.of(e.creditProductId),
                Money.of(e.requestedAmount),
                Term.ofMonths(e.termMonths),
                InterestRate.ofAnnualPercentage(e.annualInterestRate),
                Money.of(e.studyFee),
                e.requiredRequirements.stream().map(RequirementType::of)
                        .collect(Collectors.toCollection(() -> EnumSet.noneOf(RequirementType.class))),
                LoanApplicationStatus.of(e.status),
                e.requirements.stream().map(r -> new SubmittedRequirement(RequirementType.of(r.type),
                        r.documentReference, r.submittedAt)).toList(),
                e.observations.stream().map(o -> Observation.reconstitute(o.id, o.description, o.createdAt,
                        o.dueAt, o.resolvedAt)).toList(),
                payment, assessment, decision, plan, disbursement,
                e.cancellationReason, e.createdAt, e.updatedAt);
    }

    private static List<RecommendationReason> reasons(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(",")).map(RecommendationReason::valueOf).toList();
    }
}
