package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ApproveLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.AssessRiskUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.AttachRequirementUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.CancelLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.CreateLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.DisburseLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.EscalateToCommitteeUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ExpireOverdueLoanApplicationsUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.FindLoanApplicationByIdUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.FindPaymentPlanUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.FindStatusHistoryUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ObserveLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RegisterStudyFeePaymentUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RejectLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RemediateLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ResumeReviewUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.SubmitLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ApproveLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.AssessRiskCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.AttachRequirementCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.CancelLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.CreateLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.DisburseLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.EscalateToCommitteeCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ObserveLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RegisterStudyFeePaymentCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RejectLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RemediateLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.ResumeReviewCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.SubmitLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationReference;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindLoanApplicationByIdQuery;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindPaymentPlanQuery;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindStatusHistoryQuery;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.ApprovalRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.AttachRequirementRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.CancellationRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.CreateLoanApplicationRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.ObservationRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.RejectionRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.request.StudyFeePaymentRequest;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.ExpirationResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationCreatedResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.LoanApplicationResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.PaymentPlanResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.RiskAssessmentResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.dto.response.StatusChangeResponse;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.mapper.LoanApplicationRestMapper;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.DecisionAuthority;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.security.CurrentUser;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.security.Roles;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.ApiPaths;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.controller.GenericController;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.LOAN_APPLICATIONS)
public class LoanApplicationControllerImpl extends GenericController implements LoanApplicationController {

    private final CreateLoanApplicationUseCase createLoanApplicationUseCase;
    private final FindLoanApplicationByIdUseCase findLoanApplicationByIdUseCase;
    private final FindPaymentPlanUseCase findPaymentPlanUseCase;
    private final AttachRequirementUseCase attachRequirementUseCase;
    private final SubmitLoanApplicationUseCase submitLoanApplicationUseCase;
    private final RegisterStudyFeePaymentUseCase registerStudyFeePaymentUseCase;
    private final AssessRiskUseCase assessRiskUseCase;
    private final ObserveLoanApplicationUseCase observeLoanApplicationUseCase;
    private final RemediateLoanApplicationUseCase remediateLoanApplicationUseCase;
    private final ResumeReviewUseCase resumeReviewUseCase;
    private final EscalateToCommitteeUseCase escalateToCommitteeUseCase;
    private final ApproveLoanApplicationUseCase approveLoanApplicationUseCase;
    private final RejectLoanApplicationUseCase rejectLoanApplicationUseCase;
    private final DisburseLoanApplicationUseCase disburseLoanApplicationUseCase;
    private final CancelLoanApplicationUseCase cancelLoanApplicationUseCase;
    private final ExpireOverdueLoanApplicationsUseCase expireOverdueLoanApplicationsUseCase;
    private final FindStatusHistoryUseCase findStatusHistoryUseCase;
    private final CurrentUser currentUser;

    public LoanApplicationControllerImpl(CreateLoanApplicationUseCase createLoanApplicationUseCase,
                                         FindLoanApplicationByIdUseCase findLoanApplicationByIdUseCase,
                                         FindPaymentPlanUseCase findPaymentPlanUseCase,
                                         AttachRequirementUseCase attachRequirementUseCase,
                                         SubmitLoanApplicationUseCase submitLoanApplicationUseCase,
                                         RegisterStudyFeePaymentUseCase registerStudyFeePaymentUseCase,
                                         AssessRiskUseCase assessRiskUseCase,
                                         ObserveLoanApplicationUseCase observeLoanApplicationUseCase,
                                         RemediateLoanApplicationUseCase remediateLoanApplicationUseCase,
                                         ResumeReviewUseCase resumeReviewUseCase,
                                         EscalateToCommitteeUseCase escalateToCommitteeUseCase,
                                         ApproveLoanApplicationUseCase approveLoanApplicationUseCase,
                                         RejectLoanApplicationUseCase rejectLoanApplicationUseCase,
                                         DisburseLoanApplicationUseCase disburseLoanApplicationUseCase,
                                         CancelLoanApplicationUseCase cancelLoanApplicationUseCase,
                                         ExpireOverdueLoanApplicationsUseCase expireOverdueLoanApplicationsUseCase,
                                         FindStatusHistoryUseCase findStatusHistoryUseCase,
                                         CurrentUser currentUser) {
        this.createLoanApplicationUseCase = createLoanApplicationUseCase;
        this.findLoanApplicationByIdUseCase = findLoanApplicationByIdUseCase;
        this.findPaymentPlanUseCase = findPaymentPlanUseCase;
        this.attachRequirementUseCase = attachRequirementUseCase;
        this.submitLoanApplicationUseCase = submitLoanApplicationUseCase;
        this.registerStudyFeePaymentUseCase = registerStudyFeePaymentUseCase;
        this.assessRiskUseCase = assessRiskUseCase;
        this.observeLoanApplicationUseCase = observeLoanApplicationUseCase;
        this.remediateLoanApplicationUseCase = remediateLoanApplicationUseCase;
        this.resumeReviewUseCase = resumeReviewUseCase;
        this.escalateToCommitteeUseCase = escalateToCommitteeUseCase;
        this.approveLoanApplicationUseCase = approveLoanApplicationUseCase;
        this.rejectLoanApplicationUseCase = rejectLoanApplicationUseCase;
        this.disburseLoanApplicationUseCase = disburseLoanApplicationUseCase;
        this.cancelLoanApplicationUseCase = cancelLoanApplicationUseCase;
        this.expireOverdueLoanApplicationsUseCase = expireOverdueLoanApplicationsUseCase;
        this.findStatusHistoryUseCase = findStatusHistoryUseCase;
        this.currentUser = currentUser;
    }

    @Override
    public ResponseEntity<Response<LoanApplicationCreatedResponse>> create(CreateLoanApplicationRequest request,
                                                                           HttpServletRequest httpRequest) {
        LoanApplicationReference reference = createLoanApplicationUseCase.create(new CreateLoanApplicationCommand(
                request.customerId(), request.creditProductId(), request.requestedAmount(), request.termMonths()));
        return created(reference.id(), LoanApplicationRestMapper.toResponse(reference), httpRequest);
    }

    @Override
    public ResponseEntity<Response<LoanApplicationResponse>> findById(UUID id) {
        return ok(LoanApplicationRestMapper.toResponse(
                findLoanApplicationByIdUseCase.findById(new FindLoanApplicationByIdQuery(id))));
    }

    @Override
    public ResponseEntity<Response<PaymentPlanResponse>> findPaymentPlan(UUID id) {
        return ok(LoanApplicationRestMapper.toResponse(
                findPaymentPlanUseCase.findPaymentPlan(new FindPaymentPlanQuery(id))));
    }

    @Override
    public ResponseEntity<Void> attachRequirement(UUID id, AttachRequirementRequest request) {
        attachRequirementUseCase.attach(new AttachRequirementCommand(id, request.requirementType(),
                request.documentReference()));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> submit(UUID id) {
        submitLoanApplicationUseCase.submit(new SubmitLoanApplicationCommand(id));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> registerStudyFeePayment(UUID id, StudyFeePaymentRequest request) {
        registerStudyFeePaymentUseCase.register(new RegisterStudyFeePaymentCommand(id, request.amount(),
                request.paymentReference()));
        return noContent();
    }

    @Override
    public ResponseEntity<Response<RiskAssessmentResponse>> assessRisk(UUID id) {
        return ok(LoanApplicationRestMapper.toResponse(assessRiskUseCase.assess(new AssessRiskCommand(id))));
    }

    @Override
    public ResponseEntity<Void> observe(UUID id, ObservationRequest request) {
        observeLoanApplicationUseCase.observe(new ObserveLoanApplicationCommand(id, request.description()));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> remediate(UUID id) {
        remediateLoanApplicationUseCase.remediate(new RemediateLoanApplicationCommand(id));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> resumeReview(UUID id) {
        resumeReviewUseCase.resume(new ResumeReviewCommand(id));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> escalateToCommittee(UUID id) {
        escalateToCommitteeUseCase.escalate(new EscalateToCommitteeCommand(id));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> approve(UUID id, ApprovalRequest request) {
        approveLoanApplicationUseCase.approve(new ApproveLoanApplicationCommand(id, currentUser.username(),
                decisionAuthorities(), request.justification()));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> reject(UUID id, RejectionRequest request) {
        rejectLoanApplicationUseCase.reject(
                new RejectLoanApplicationCommand(id, currentUser.username(), decisionAuthorities(), request.reason()));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> disburse(UUID id) {
        disburseLoanApplicationUseCase.disburse(new DisburseLoanApplicationCommand(id, currentUser.username()));
        return noContent();
    }

    @Override
    public ResponseEntity<Void> cancel(UUID id, CancellationRequest request) {
        cancelLoanApplicationUseCase.cancel(new CancelLoanApplicationCommand(id, request.reason()));
        return noContent();
    }

    @Override
    public ResponseEntity<Response<ExpirationResponse>> expireOverdue() {
        return ok(new ExpirationResponse(expireOverdueLoanApplicationsUseCase.expireOverdue()));
    }

    @Override
    public ResponseEntity<Response<List<StatusChangeResponse>>> findStatusHistory(UUID id) {
        return ok(findStatusHistoryUseCase.findHistory(new FindStatusHistoryQuery(id)).stream()
                .map(c -> new StatusChangeResponse(c.fromStatus(), c.toStatus(), c.occurredOn()))
                .toList());
    }

    /** Traduce los roles del token a las atribuciones de negocio que entiende el dominio (RN-07b). */
    private Set<DecisionAuthority> decisionAuthorities() {
        Set<String> roles = currentUser.roles();
        Set<DecisionAuthority> authorities = EnumSet.noneOf(DecisionAuthority.class);
        if (roles.contains(Roles.ANALYST)) {
            authorities.add(DecisionAuthority.ANALYST);
        }
        if (roles.contains(Roles.COMMITTEE)) {
            authorities.add(DecisionAuthority.COMMITTEE);
        }
        return authorities;
    }
}
