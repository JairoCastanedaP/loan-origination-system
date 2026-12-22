package com.co.bank.credit.loan_origination_system.loanapplication.application;

import com.co.bank.credit.loan_origination_system.creditproduct.application.InMemoryCreditProductStore;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProduct;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductId;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductType;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.InterestRate;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.RequirementType;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.Term;
import com.co.bank.credit.loan_origination_system.customer.application.InMemoryCustomerStore;
import com.co.bank.credit.loan_origination_system.customer.domain.Customer;
import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.AttachRequirementCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.CreateLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RegisterStudyFeePaymentCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.SubmitLoanApplicationCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.AttachRequirementService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.CreateLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.RegisterStudyFeePaymentService;
import com.co.bank.credit.loan_origination_system.loanapplication.application.service.SubmitLoanApplicationService;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditPolicy;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditScore;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplication;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.shared.application.MutableClock;
import com.co.bank.credit.loan_origination_system.shared.application.RecordingEventPublisher;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentType;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Email;
import com.co.bank.credit.loan_origination_system.shared.domain.model.FirstName;
import com.co.bank.credit.loan_origination_system.shared.domain.model.LastName;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;
import com.co.bank.credit.loan_origination_system.shared.domain.model.PhoneNumber;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Arma los dobles de prueba y un producto de libre inversión (24% E.A., 1M a 100M, 12 a 60 meses,
 * tarifa 80.000) para llevar solicitudes hasta el estado que necesita cada prueba.
 */
public class LoanApplicationTestContext {

    public static final Instant START = Instant.parse("2026-11-30T15:00:00Z");
    public static final BigDecimal STUDY_FEE = new BigDecimal("80000");

    public final MutableClock clock = new MutableClock(START, ZoneId.of("America/Bogota"));
    public final InMemoryCustomerStore customers = new InMemoryCustomerStore();
    public final InMemoryCreditProductStore products = new InMemoryCreditProductStore();
    public final InMemoryLoanApplicationStore applications = new InMemoryLoanApplicationStore();
    public final RecordingEventPublisher events = new RecordingEventPublisher();
    public final CreditPolicy policy = CreditPolicy.standard();
    public final CreditProduct personalLoan;

    /** Scores que devuelve la central de riesgo simulada, por número de documento. */
    private final Map<String, Integer> scores = new HashMap<>();

    public LoanApplicationTestContext() {
        personalLoan = CreditProduct.create(CreditProductId.generate(), "Libre inversión",
                CreditProductType.PERSONAL_LOAN, InterestRate.ofAnnualPercentage("24"), Money.of("1000000"),
                Money.of("100000000"), Term.ofMonths(12), Term.ofMonths(60), Money.of(STUDY_FEE),
                EnumSet.of(RequirementType.IDENTITY_DOCUMENT, RequirementType.EMPLOYMENT_CERTIFICATE));
        products.save(personalLoan);
    }

    public CreditScore scoreOf(DocumentNumber document) {
        return CreditScore.of(scores.getOrDefault(document.getNumber(), 720));
    }

    public CustomerId customer(String document, int score, String monthlyIncome) {
        Customer customer = Customer.create(CustomerId.generate(), DocumentNumber.of(DocumentType.CC, document),
                FirstName.of("Laura"), LastName.of("Gómez"), Email.of("laura@example.com"),
                PhoneNumber.of("3001234567"), Money.of(monthlyIncome));
        customers.save(customer);
        scores.put(document, score);
        return customer.getId();
    }

    public UUID draft(CustomerId customerId, String amount, int months) {
        return new CreateLoanApplicationService(applications, applications, customers, products, events, clock)
                .create(new CreateLoanApplicationCommand(customerId.getValue(), personalLoan.getId().getValue(),
                        new BigDecimal(amount), months))
                .id();
    }

    /** Solicitud con requisitos cargados, radicada y con la tarifa pagada. */
    public UUID underReview(CustomerId customerId, String amount, int months) {
        UUID id = draft(customerId, amount, months);
        AttachRequirementService attach = new AttachRequirementService(applications, events, clock);
        attach.attach(new AttachRequirementCommand(id, "IDENTITY_DOCUMENT", "cc.pdf"));
        attach.attach(new AttachRequirementCommand(id, "EMPLOYMENT_CERTIFICATE", "certificado.pdf"));
        new SubmitLoanApplicationService(applications, events, clock).submit(new SubmitLoanApplicationCommand(id));
        new RegisterStudyFeePaymentService(applications, events, clock)
                .register(new RegisterStudyFeePaymentCommand(id, STUDY_FEE, "PSE-001"));
        events.clear();
        return id;
    }

    public LoanApplication stored(UUID id) {
        return applications.findById(LoanApplicationId.of(id)).orElseThrow();
    }
}
