package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.config;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductCommandPort;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerCommandPort;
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
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RecordStatusChangeUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ObserveLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RegisterStudyFeePaymentUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RejectLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RemediateLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ResumeReviewUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.SubmitLoanApplicationUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.ApplicationNumberGeneratorPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationQueryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.StatusHistoryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.ApproveLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.AssessRiskService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.AttachRequirementService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.CancelLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.CreateLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.DisburseLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.EscalateToCommitteeService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.ExpireOverdueLoanApplicationsService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.FindLoanApplicationByIdService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.FindPaymentPlanService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.FindStatusHistoryService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.RecordStatusChangeService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.ObserveLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.RegisterStudyFeePaymentService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.RejectLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.RemediateLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.ResumeReviewService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.SubmitLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditPolicy;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Crea los casos de uso de la solicitud de crédito y la política de crédito configurada.
 */
@Configuration
@EnableConfigurationProperties(CreditPolicyProperties.class)
public class LoanApplicationConfig {

    @Bean
    CreditPolicy creditPolicy(CreditPolicyProperties properties) {
        return properties.toPolicy();
    }

    // ------------------------------------------------------------------ radicación

    @Bean
    CreateLoanApplicationUseCase createLoanApplicationUseCase(LoanApplicationCommandPort commandPort,
                                                              ApplicationNumberGeneratorPort numberGenerator,
                                                              CustomerCommandPort customerCommandPort,
                                                              CreditProductCommandPort creditProductCommandPort,
                                                              PublishDomainEventsPort events, Clock clock) {
        return new CreateLoanApplicationService(commandPort, numberGenerator, customerCommandPort,
                creditProductCommandPort, events, clock);
    }

    @Bean
    AttachRequirementUseCase attachRequirementUseCase(LoanApplicationCommandPort commandPort,
                                                      PublishDomainEventsPort events, Clock clock) {
        return new AttachRequirementService(commandPort, events, clock);
    }

    @Bean
    SubmitLoanApplicationUseCase submitLoanApplicationUseCase(LoanApplicationCommandPort commandPort,
                                                              PublishDomainEventsPort events, Clock clock) {
        return new SubmitLoanApplicationService(commandPort, events, clock);
    }

    @Bean
    RegisterStudyFeePaymentUseCase registerStudyFeePaymentUseCase(LoanApplicationCommandPort commandPort,
                                                                  PublishDomainEventsPort events, Clock clock) {
        return new RegisterStudyFeePaymentService(commandPort, events, clock);
    }

    // ------------------------------------------------------------------ estudio

    @Bean
    AssessRiskUseCase assessRiskUseCase(LoanApplicationCommandPort commandPort, PublishDomainEventsPort events,
                                        Clock clock, CustomerCommandPort customerCommandPort,
                                        RiskBureauPort riskBureauPort, CreditPolicy policy) {
        return new AssessRiskService(commandPort, events, clock, customerCommandPort, riskBureauPort, policy);
    }

    @Bean
    ObserveLoanApplicationUseCase observeLoanApplicationUseCase(LoanApplicationCommandPort commandPort,
                                                                PublishDomainEventsPort events, Clock clock,
                                                                CreditPolicy policy) {
        return new ObserveLoanApplicationService(commandPort, events, clock, policy);
    }

    @Bean
    RemediateLoanApplicationUseCase remediateLoanApplicationUseCase(LoanApplicationCommandPort commandPort,
                                                                    PublishDomainEventsPort events, Clock clock) {
        return new RemediateLoanApplicationService(commandPort, events, clock);
    }

    @Bean
    ResumeReviewUseCase resumeReviewUseCase(LoanApplicationCommandPort commandPort, PublishDomainEventsPort events,
                                            Clock clock) {
        return new ResumeReviewService(commandPort, events, clock);
    }

    @Bean
    ExpireOverdueLoanApplicationsUseCase expireOverdueLoanApplicationsUseCase(LoanApplicationCommandPort commandPort,
                                                                              PublishDomainEventsPort events,
                                                                              Clock clock) {
        return new ExpireOverdueLoanApplicationsService(commandPort, events, clock);
    }

    // ------------------------------------------------------------------ decisión y cierre

    @Bean
    EscalateToCommitteeUseCase escalateToCommitteeUseCase(LoanApplicationCommandPort commandPort,
                                                          PublishDomainEventsPort events, Clock clock,
                                                          CreditPolicy policy) {
        return new EscalateToCommitteeService(commandPort, events, clock, policy);
    }

    @Bean
    ApproveLoanApplicationUseCase approveLoanApplicationUseCase(LoanApplicationCommandPort commandPort,
                                                                PublishDomainEventsPort events, Clock clock,
                                                                CreditPolicy policy) {
        return new ApproveLoanApplicationService(commandPort, events, clock, policy);
    }

    @Bean
    RejectLoanApplicationUseCase rejectLoanApplicationUseCase(LoanApplicationCommandPort commandPort,
                                                              PublishDomainEventsPort events, Clock clock,
                                                              CreditPolicy policy) {
        return new RejectLoanApplicationService(commandPort, events, clock, policy);
    }

    @Bean
    DisburseLoanApplicationUseCase disburseLoanApplicationUseCase(LoanApplicationCommandPort commandPort,
                                                                  PublishDomainEventsPort events, Clock clock) {
        return new DisburseLoanApplicationService(commandPort, events, clock);
    }

    @Bean
    CancelLoanApplicationUseCase cancelLoanApplicationUseCase(LoanApplicationCommandPort commandPort,
                                                              PublishDomainEventsPort events, Clock clock) {
        return new CancelLoanApplicationService(commandPort, events, clock);
    }

    // ------------------------------------------------------------------ consultas

    @Bean
    FindLoanApplicationByIdUseCase findLoanApplicationByIdUseCase(LoanApplicationQueryPort queryPort) {
        return new FindLoanApplicationByIdService(queryPort);
    }

    @Bean
    FindPaymentPlanUseCase findPaymentPlanUseCase(LoanApplicationQueryPort queryPort) {
        return new FindPaymentPlanService(queryPort);
    }

    // ------------------------------------------------------------------ seguimiento (RF-19)

    @Bean
    RecordStatusChangeUseCase recordStatusChangeUseCase(StatusHistoryPort statusHistoryPort) {
        return new RecordStatusChangeService(statusHistoryPort);
    }

    @Bean
    FindStatusHistoryUseCase findStatusHistoryUseCase(StatusHistoryPort statusHistoryPort,
                                                      LoanApplicationQueryPort queryPort) {
        return new FindStatusHistoryService(statusHistoryPort, queryPort);
    }
}
