package com.co.bank.credit.loan_origination_system.customer.infrastructure.config;

import com.co.bank.credit.loan_origination_system.customer.application.port.in.FindCustomerByDocumentUseCase;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.FindCustomerByIdUseCase;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.RegisterCustomerUseCase;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerCommandPort;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerQueryPort;
import com.co.bank.credit.loan_origination_system.customer.application.service.FindCustomerByDocumentService;
import com.co.bank.credit.loan_origination_system.customer.application.service.FindCustomerByIdService;
import com.co.bank.credit.loan_origination_system.customer.application.service.RegisterCustomerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Crea los casos de uso de clientes. Los servicios no tienen anotaciones de Spring.
 */
@Configuration
public class CustomerConfig {

    @Bean
    RegisterCustomerUseCase registerCustomerUseCase(CustomerCommandPort customerCommandPort) {
        return new RegisterCustomerService(customerCommandPort);
    }

    @Bean
    FindCustomerByIdUseCase findCustomerByIdUseCase(CustomerQueryPort customerQueryPort) {
        return new FindCustomerByIdService(customerQueryPort);
    }

    @Bean
    FindCustomerByDocumentUseCase findCustomerByDocumentUseCase(CustomerQueryPort customerQueryPort) {
        return new FindCustomerByDocumentService(customerQueryPort);
    }
}
