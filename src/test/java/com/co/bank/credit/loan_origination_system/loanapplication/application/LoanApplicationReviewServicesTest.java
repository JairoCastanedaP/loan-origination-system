package com.co.bank.credit.loan_origination_system.loanapplication.application;

import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.LoanApplicationNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.PaymentPlanNotFoundException;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ApproveLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.AssessRiskCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.AttachRequirementCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.CancelLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.DisburseLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.EscalateToCommitteeCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ObserveLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RejectLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RemediateLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ResumeReviewCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.PaymentPlanView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.RiskAssessmentView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindLoanApplicationByIdQuery;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindPaymentPlanQuery;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.ApproveLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.AssessRiskService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.AttachRequirementService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.CancelLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.DisburseLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.EscalateToCommitteeService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.ExpireOverdueLoanApplicationsService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.FindLoanApplicationByIdService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.FindPaymentPlanService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.ObserveLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.RejectLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.RemediateLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.ResumeReviewService;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.DecisionAuthority;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationStatus;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationApproved;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationDisbursed;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationExpired;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationObserved;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationRejected;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationRemediated;
import com.co.bank.credit.loan_origination_system.shared.domain.exception.BusinessRuleException;
import com.co.bank.credit.loan_origination_system.shared.domain.exception.ValueObjectException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Segundo tramo del flujo: evaluación, observaciones, decisión, desembolso, cancelación,
 * vencimiento y consultas (RF-09 a RF-18).
 */
class LoanApplicationReviewServicesTest {

    private static final Set<DecisionAuthority> ANALYST = Set.of(DecisionAuthority.ANALYST);
    private static final Set<DecisionAuthority> COMMITTEE = Set.of(DecisionAuthority.COMMITTEE);

    private final LoanApplicationTestContext ctx = new LoanApplicationTestContext();

    private final AssessRiskService assess = new AssessRiskService(ctx.applications, ctx.events, ctx.clock,
            ctx.customers, ctx::scoreOf, ctx.policy);
    private final ObserveLoanApplicationService observe =
            new ObserveLoanApplicationService(ctx.applications, ctx.events, ctx.clock, ctx.policy);
    private final RemediateLoanApplicationService remediate =
            new RemediateLoanApplicationService(ctx.applications, ctx.events, ctx.clock);
    private final ResumeReviewService resume = new ResumeReviewService(ctx.applications, ctx.events, ctx.clock);
    private final EscalateToCommitteeService escalate =
            new EscalateToCommitteeService(ctx.applications, ctx.events, ctx.clock, ctx.policy);
    private final ApproveLoanApplicationService approve =
            new ApproveLoanApplicationService(ctx.applications, ctx.events, ctx.clock, ctx.policy);
    private final RejectLoanApplicationService reject =
            new RejectLoanApplicationService(ctx.applications, ctx.events, ctx.clock, ctx.policy);
    private final DisburseLoanApplicationService disburse =
            new DisburseLoanApplicationService(ctx.applications, ctx.events, ctx.clock);
    private final CancelLoanApplicationService cancel =
            new CancelLoanApplicationService(ctx.applications, ctx.events, ctx.clock);
    private final ExpireOverdueLoanApplicationsService expire =
            new ExpireOverdueLoanApplicationsService(ctx.applications, ctx.events, ctx.clock);
    private final FindLoanApplicationByIdService findById = new FindLoanApplicationByIdService(ctx.applications);
    private final FindPaymentPlanService findPlan = new FindPaymentPlanService(ctx.applications);

    private final CustomerId laura = ctx.customer("1020304050", 720, "5000000");

    @Test
    void approvalPathFromAssessmentToDisbursement() {
        UUID id = ctx.underReview(laura, "10000000", 12);

        RiskAssessmentView assessment = assess.assess(new AssessRiskCommand(id));
        approve.approve(new ApproveLoanApplicationCommand(id, "analista-01", ANALYST, null));
        disburse.disburse(new DisburseLoanApplicationCommand(id, "operaciones-01"));

        assertThat(assessment.score()).isEqualTo(720);
        assertThat(assessment.monthlyInstallment()).isEqualByComparingTo("934525.09");
        assertThat(assessment.monthlyIncome()).isEqualByComparingTo("5000000");
        assertThat(assessment.recommendation()).isEqualTo("APPROVE");

        LoanApplicationView view = findById.findById(new FindLoanApplicationByIdQuery(id));
        assertThat(view.status()).isEqualTo("DISBURSED");
        assertThat(view.decision().followsRecommendation()).isTrue();
        assertThat(view.disbursement().amount()).isEqualByComparingTo("10000000");
        assertThat(ctx.events.published(LoanApplicationApproved.class)).hasSize(1);
        assertThat(ctx.events.published(LoanApplicationDisbursed.class)).hasSize(1);
    }

    @Test
    void rf16PaymentPlanIsAvailableOnlyAfterApproval() {
        UUID id = ctx.underReview(laura, "10000000", 12);
        assess.assess(new AssessRiskCommand(id));

        assertThatThrownBy(() -> findPlan.findPaymentPlan(new FindPaymentPlanQuery(id)))
                .isInstanceOf(PaymentPlanNotFoundException.class);

        approve.approve(new ApproveLoanApplicationCommand(id, "analista-01", ANALYST, null));
        PaymentPlanView plan = findPlan.findPaymentPlan(new FindPaymentPlanQuery(id));

        assertThat(plan.installments()).hasSize(12);
        assertThat(plan.monthlyInstallment()).isEqualByComparingTo("934525.09");
        assertThat(plan.installments()).last()
                .satisfies(last -> assertThat(last.balance()).isEqualByComparingTo("0"));
    }

    @Test
    void rn06LowScoreRecommendsRejection() {
        CustomerId pedro = ctx.customer("80706050", 450, "5000000");
        UUID id = ctx.underReview(pedro, "10000000", 12);

        RiskAssessmentView assessment = assess.assess(new AssessRiskCommand(id));

        assertThat(assessment.recommendation()).isEqualTo("REJECT");
        assertThat(assessment.reasons()).containsExactly("INSUFFICIENT_SCORE");
    }

    @Test
    void rn09aAnalystCanApproveAgainstTheRecommendationWithJustification() {
        CustomerId pedro = ctx.customer("80706050", 450, "5000000");
        UUID id = ctx.underReview(pedro, "10000000", 12);
        assess.assess(new AssessRiskCommand(id));

        assertThatThrownBy(() -> approve.approve(new ApproveLoanApplicationCommand(id, "analista-01", ANALYST, " ")))
                .isInstanceOf(BusinessRuleException.class).extracting("ruleCode").isEqualTo("RN-09a");

        approve.approve(new ApproveLoanApplicationCommand(id, "analista-01", ANALYST, "Cliente con codeudor solvente"));

        LoanApplicationView view = findById.findById(new FindLoanApplicationByIdQuery(id));
        assertThat(view.status()).isEqualTo("APPROVED");
        assertThat(view.decision().followsRecommendation()).isFalse();
        assertThat(view.decision().justification()).isEqualTo("Cliente con codeudor solvente");
    }

    @Test
    void rn09RejectionNeedsAReason() {
        UUID id = ctx.underReview(laura, "10000000", 12);
        assess.assess(new AssessRiskCommand(id));

        assertThatThrownBy(() -> reject.reject(new RejectLoanApplicationCommand(id, "analista-01", ANALYST, "")))
                .isInstanceOf(ValueObjectException.class);

        reject.reject(new RejectLoanApplicationCommand(id, "analista-01", ANALYST, "Inconsistencias en el certificado"));

        assertThat(ctx.stored(id).getStatus()).isEqualTo(LoanApplicationStatus.REJECTED);
        assertThat(ctx.events.published(LoanApplicationRejected.class)).singleElement()
                .satisfies(e -> assertThat(e.reason()).isEqualTo("Inconsistencias en el certificado"));
    }

    @Test
    void decisionRequiresARiskAssessment() {
        UUID id = ctx.underReview(laura, "10000000", 12);

        assertThatThrownBy(() -> approve.approve(new ApproveLoanApplicationCommand(id, "analista-01", ANALYST, null)))
                .isInstanceOf(BusinessRuleException.class).extracting("ruleCode").isEqualTo("RISK_NOT_ASSESSED");
    }

    @Test
    void rn07HighAmountsAreDecidedByTheCommittee() {
        CustomerId rich = ctx.customer("51525354", 800, "9000000");
        UUID id = ctx.underReview(rich, "60000000", 60);
        assess.assess(new AssessRiskCommand(id));

        assertThatThrownBy(() -> approve.approve(new ApproveLoanApplicationCommand(id, "analista-01", ANALYST, null)))
                .isInstanceOf(BusinessRuleException.class).extracting("ruleCode").isEqualTo("RN-07");

        escalate.escalate(new EscalateToCommitteeCommand(id));
        approve.approve(new ApproveLoanApplicationCommand(id, "comite-credito", COMMITTEE, null));

        assertThat(findById.findById(new FindLoanApplicationByIdQuery(id)).decision().byCommittee()).isTrue();
    }

    @Test
    void observeRemediateAndResumeReview() {
        UUID id = ctx.underReview(laura, "10000000", 12);
        assess.assess(new AssessRiskCommand(id));

        observe.observe(new ObserveLoanApplicationCommand(id, "El certificado laboral está vencido"));
        assertThat(ctx.events.published(LoanApplicationObserved.class)).singleElement()
                .satisfies(e -> assertThat(e.remediationDueAt())
                        .isEqualTo(LoanApplicationTestContext.START.plus(Duration.ofDays(5))));

        ctx.clock.advance(Duration.ofDays(2));
        new AttachRequirementService(ctx.applications, ctx.events, ctx.clock)
                .attach(new AttachRequirementCommand(id, "EMPLOYMENT_CERTIFICATE", "certificado-nuevo.pdf"));
        remediate.remediate(new RemediateLoanApplicationCommand(id));
        resume.resume(new ResumeReviewCommand(id));

        LoanApplicationView view = findById.findById(new FindLoanApplicationByIdQuery(id));
        assertThat(view.status()).isEqualTo("UNDER_REVIEW");
        assertThat(view.riskAssessment()).as("se debe evaluar de nuevo").isNull();
        assertThat(view.observations()).allSatisfy(o -> assertThat(o.resolvedAt()).isNotNull());
        assertThat(ctx.events.published(LoanApplicationRemediated.class)).hasSize(1);
    }

    @Test
    void rf13ExpiresOnlyOverdueApplications() {
        UUID first = ctx.underReview(laura, "10000000", 12);
        observe.observe(new ObserveLoanApplicationCommand(first, "Falta el extracto bancario"));

        ctx.clock.advance(Duration.ofDays(3));
        CustomerId pedro = ctx.customer("80706050", 720, "5000000");
        UUID second = ctx.underReview(pedro, "10000000", 12);
        observe.observe(new ObserveLoanApplicationCommand(second, "Falta el extracto bancario"));

        ctx.clock.advance(Duration.ofDays(2).plusSeconds(1));
        assertThat(expire.expireOverdue()).isEqualTo(1);

        assertThat(ctx.stored(first).getStatus()).isEqualTo(LoanApplicationStatus.EXPIRED);
        assertThat(ctx.stored(second).getStatus()).isEqualTo(LoanApplicationStatus.OBSERVED);
        assertThat(ctx.events.published(LoanApplicationExpired.class)).hasSize(1);
        assertThat(expire.expireOverdue()).isZero();
    }

    @Test
    void rn11CustomerCanCancelOnlyBeforeReview() {
        UUID draft = ctx.draft(laura, "10000000", 12);
        cancel.cancel(new CancelLoanApplicationCommand(draft, "Ya no lo necesito"));
        assertThat(ctx.stored(draft).getStatus()).isEqualTo(LoanApplicationStatus.CANCELLED);

        UUID inReview = ctx.underReview(laura, "10000000", 12);
        assertThatThrownBy(() -> cancel.cancel(new CancelLoanApplicationCommand(inReview, "Ya no lo necesito")))
                .isInstanceOf(BusinessRuleException.class).extracting("ruleCode").isEqualTo("INVALID_TRANSITION");
    }

    @Test
    void failedActionsDoNotPublishEvents() {
        UUID id = ctx.underReview(laura, "10000000", 12);

        assertThatThrownBy(() -> disburse.disburse(new DisburseLoanApplicationCommand(id, "operaciones-01")))
                .isInstanceOf(BusinessRuleException.class);
        assertThat(ctx.events.published()).isEmpty();
    }

    @Test
    void unknownApplicationIsNotFound() {
        UUID unknown = UUID.randomUUID();

        assertThatThrownBy(() -> assess.assess(new AssessRiskCommand(unknown)))
                .isInstanceOf(LoanApplicationNotFoundException.class);
        assertThatThrownBy(() -> findById.findById(new FindLoanApplicationByIdQuery(unknown)))
                .isInstanceOf(LoanApplicationNotFoundException.class);
        assertThatThrownBy(() -> findPlan.findPaymentPlan(new FindPaymentPlanQuery(unknown)))
                .isInstanceOf(LoanApplicationNotFoundException.class);
    }

    @Test
    void amountsInViewsKeepTwoDecimals() {
        UUID id = ctx.underReview(laura, "10000000", 12);

        assertThat(findById.findById(new FindLoanApplicationByIdQuery(id)).requestedAmount())
                .isEqualTo(new BigDecimal("10000000.00"));
    }
}
