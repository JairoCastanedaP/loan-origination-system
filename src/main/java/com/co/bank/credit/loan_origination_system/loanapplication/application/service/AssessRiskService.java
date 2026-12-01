package com.co.bank.credit.loan_origination_system.loanapplication.application.service;

import com.co.bank.credit.loan_origination_system.customer.application.exception.CustomerNotFoundException;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerCommandPort;
import com.co.bank.credit.loan_origination_system.customer.domain.Customer;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.AssessRiskUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.AssessRiskCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.RiskAssessmentView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationCommandPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditPolicy;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditScore;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.RiskAssessment;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.PublishDomainEventsPort;

import java.time.Clock;
import java.util.Objects;

/**
 * Consulta el score en la central de riesgo, toma el ingreso registrado del cliente y deja
 * que el dominio calcule la cuota y la recomendación. La decisión la toma después el analista.
 */
public class AssessRiskService extends LoanApplicationActionService implements AssessRiskUseCase {

    private final CustomerCommandPort customerCommandPort;
    private final RiskBureauPort riskBureauPort;
    private final CreditPolicy policy;

    public AssessRiskService(LoanApplicationCommandPort loanApplicationCommandPort,
                             PublishDomainEventsPort publishDomainEventsPort, Clock clock,
                             CustomerCommandPort customerCommandPort, RiskBureauPort riskBureauPort,
                             CreditPolicy policy) {
        super(loanApplicationCommandPort, publishDomainEventsPort, clock);
        this.customerCommandPort = Objects.requireNonNull(customerCommandPort, "customerCommandPort cannot be null");
        this.riskBureauPort = Objects.requireNonNull(riskBureauPort, "riskBureauPort cannot be null");
        this.policy = Objects.requireNonNull(policy, "policy cannot be null");
    }

    @Override
    public RiskAssessmentView assess(AssessRiskCommand command) {
        Objects.requireNonNull(command, "command cannot be null");
        LoanApplication application = load(command.loanApplicationId());
        Customer customer = customerCommandPort.findById(application.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(application.getCustomerId()));

        CreditScore score = riskBureauPort.consultScore(customer.getDocument());
        RiskAssessment assessment = application.assessRisk(score, customer.getMonthlyIncome(), policy, now());

        saveAndPublish(application);
        return RiskAssessmentView.from(assessment);
    }
}
