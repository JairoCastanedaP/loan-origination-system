package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.config;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.CreateCreditProductUseCase;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.FindCreditProductByIdUseCase;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductCommandPort;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductQueryPort;
import com.co.bank.credit.loan_origination_system.creditproduct.application.service.CreateCreditProductService;
import com.co.bank.credit.loan_origination_system.creditproduct.application.service.FindCreditProductByIdService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CreditProductConfig {

    @Bean
    CreateCreditProductUseCase createCreditProductUseCase(CreditProductCommandPort creditProductCommandPort) {
        return new CreateCreditProductService(creditProductCommandPort);
    }

    @Bean
    FindCreditProductByIdUseCase findCreditProductByIdUseCase(CreditProductQueryPort creditProductQueryPort) {
        return new FindCreditProductByIdService(creditProductQueryPort);
    }
}
