package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.loanapplication.application.exception.LoanApplicationNotFoundException;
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
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.CreateLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.DisburseLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationReference;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.RiskAssessmentView;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.DecisionAuthority;
import com.co.bank.credit.loan_origination_system.shared.domain.exception.BusinessRuleException;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.CurrentTrace;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.security.CurrentUser;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.security.Roles;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.security.SecurityConfig;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.security.SecurityErrorHandlers;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de la rebanada web ({@code @WebMvcTest}): solo el adaptador REST de solicitudes.
 * <p>
 * Spring levanta el controlador, la validación de los DTO, el manejo global de errores, el JSON y la seguridad, pero
 * <b>ningún servicio ni base de datos</b>: los casos de uso son dobles de Mockito. Así se prueba que el adaptador
 * traduce bien en las dos direcciones (HTTP → comando, vista o excepción → HTTP), aislado del núcleo, igual que el
 * núcleo se prueba sin el adaptador. El token no se valida aquí (eso lo cubre {@code SecurityApiTest}): se usa un JWT
 * ya autenticado con los roles de cada caso.
 */
@WebMvcTest(LoanApplicationControllerImpl.class)
@Import({SecurityConfig.class, SecurityErrorHandlers.class, CurrentUser.class, CurrentTrace.class})
class LoanApplicationControllerWebMvcTest {

    private static final String LOANS = "/api/v1/loan-applications";
    private static final UUID ID = UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e");

    @Autowired
    private MockMvc mockMvc;

    // Los casos de uso que usa el controlador: dobles de Mockito, sin servicios reales
    @MockitoBean private CreateLoanApplicationUseCase createLoanApplication;
    @MockitoBean private FindLoanApplicationByIdUseCase findLoanApplicationById;
    @MockitoBean private FindPaymentPlanUseCase findPaymentPlan;
    @MockitoBean private AttachRequirementUseCase attachRequirement;
    @MockitoBean private SubmitLoanApplicationUseCase submitLoanApplication;
    @MockitoBean private RegisterStudyFeePaymentUseCase registerStudyFeePayment;
    @MockitoBean private AssessRiskUseCase assessRisk;
    @MockitoBean private ObserveLoanApplicationUseCase observeLoanApplication;
    @MockitoBean private RemediateLoanApplicationUseCase remediateLoanApplication;
    @MockitoBean private ResumeReviewUseCase resumeReview;
    @MockitoBean private EscalateToCommitteeUseCase escalateToCommittee;
    @MockitoBean private ApproveLoanApplicationUseCase approveLoanApplication;
    @MockitoBean private RejectLoanApplicationUseCase rejectLoanApplication;
    @MockitoBean private DisburseLoanApplicationUseCase disburseLoanApplication;
    @MockitoBean private CancelLoanApplicationUseCase cancelLoanApplication;
    @MockitoBean private ExpireOverdueLoanApplicationsUseCase expireOverdueLoanApplications;
    @MockitoBean private FindStatusHistoryUseCase findStatusHistory;

    /** La cadena de seguridad lo necesita; con un JWT ya autenticado no se llega a usar. */
    @MockitoBean private AuthenticationManagerResolver<HttpServletRequest> trustedIssuersResolver;

    private static JwtRequestPostProcessor user(String username, String role) {
        return jwt().jwt(token -> token.subject(username)).authorities(new SimpleGrantedAuthority(Roles.PREFIX + role.toUpperCase()));
    }

    // ------------------------------------------------------------------ HTTP → comando

    @Test
    void createTranslatesTheBodyIntoACommandAndAnswers201WithLocation() throws Exception {
        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        given(createLoanApplication.create(any())).willReturn(new LoanApplicationReference(ID, "LOS-2026-000001"));

        mockMvc.perform(post(LOANS).with(user("laura", "customer"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":"%s","creditProductId":"%s","requestedAmount":10000000,"termMonths":24}
                                """.formatted(customerId, productId)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith(LOANS + "/" + ID)))
                .andExpect(jsonPath("$.header.status").value(201))
                .andExpect(jsonPath("$.data.applicationNumber").value("LOS-2026-000001"));

        verify(createLoanApplication).create(
                new CreateLoanApplicationCommand(customerId, productId, new BigDecimal("10000000"), 24));
    }

    @Test
    void assessRiskBuildsTheCommandFromTheUrlAndReturnsTheViewAsDto() throws Exception {
        given(assessRisk.assess(any())).willReturn(new RiskAssessmentView(750, new BigDecimal("517326.39"),
                new BigDecimal("5000000.00"), new BigDecimal("0.1035"), "APPROVE", List.of(),
                Instant.parse("2026-12-24T15:00:00Z")));

        mockMvc.perform(post(LOANS + "/" + ID + "/risk-assessment").with(user("ana.analista", "analyst")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(750))
                .andExpect(jsonPath("$.data.monthlyInstallment").value(517326.39))
                .andExpect(jsonPath("$.data.paymentCapacityRatio").value(0.1035))
                .andExpect(jsonPath("$.data.recommendation").value("APPROVE"));

        verify(assessRisk).assess(new AssessRiskCommand(ID));
    }

    @Test
    void whoDecidesComesFromTheTokenNeverFromTheBody() throws Exception {
        mockMvc.perform(post(LOANS + "/" + ID + "/approval").with(user("carlos.comite", "committee"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"justification":"Codeudor solvente","decidedBy":"intruso"}
                                """))
                .andExpect(status().isNoContent());

        verify(approveLoanApplication).approve(new ApproveLoanApplicationCommand(ID, "carlos.comite",
                Set.of(DecisionAuthority.COMMITTEE), "Codeudor solvente"));
    }

    @Test
    void disbursementHasNoBodyAndRecordsTheAuthenticatedAnalyst() throws Exception {
        mockMvc.perform(post(LOANS + "/" + ID + "/disbursement").with(user("ana.analista", "analyst")))
                .andExpect(status().isNoContent());

        verify(disburseLoanApplication).disburse(new DisburseLoanApplicationCommand(ID, "ana.analista"));
    }

    // ------------------------------------------------------------------ validación: el caso de uso no se llama

    @Test
    void anInvalidBodyIsRejectedWith400AndTheUseCaseIsNeverCalled() throws Exception {
        mockMvc.perform(post(LOANS).with(user("laura", "customer"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"requestedAmount":-5,"termMonths":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.customerId").value("El cliente es obligatorio"))
                .andExpect(jsonPath("$.fieldErrors.requestedAmount").value("El monto debe ser mayor que cero"));

        verifyNoInteractions(createLoanApplication);
    }

    @Test
    void anIdThatIsNotAUuidIsA400() throws Exception {
        mockMvc.perform(post(LOANS + "/no-es-un-uuid/risk-assessment").with(user("ana.analista", "analyst")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(assessRisk);
    }

    // ------------------------------------------------------------------ excepción → HTTP

    @Test
    void aMissingApplicationIsA404() throws Exception {
        given(assessRisk.assess(any())).willThrow(new LoanApplicationNotFoundException(ID));

        mockMvc.perform(post(LOANS + "/" + ID + "/risk-assessment").with(user("ana.analista", "analyst")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value(LOANS + "/" + ID + "/risk-assessment"));
    }

    @Test
    void aBrokenBusinessRuleIsA422WithItsRuleCode() throws Exception {
        willThrow(new BusinessRuleException("RN-09a",
                        "Approving against the automatic recommendation requires a justification"))
                .given(approveLoanApplication).approve(any());

        mockMvc.perform(post(LOANS + "/" + ID + "/approval").with(user("ana.analista", "analyst"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.code").value("RN-09a"));
    }

    // ------------------------------------------------------------------ seguridad en el adaptador

    @Test
    void withoutATokenTheRequestNeverReachesTheController() throws Exception {
        mockMvc.perform(post(LOANS + "/" + ID + "/risk-assessment"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        verifyNoInteractions(assessRisk);
    }

    @Test
    void aRoleWithoutPermissionGets403AndTheUseCaseIsNeverCalled() throws Exception {
        mockMvc.perform(post(LOANS + "/" + ID + "/risk-assessment").with(user("laura", "customer")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        verifyNoInteractions(assessRisk);
    }
}
