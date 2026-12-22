package com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.mapper;

import com.co.bank.credit.loan_origination_system.customer.application.port.in.command.RegisterCustomerCommand;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.model.CustomerView;
import com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.dto.request.RegisterCustomerRequest;
import com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.dto.response.CustomerResponse;

public final class CustomerRestMapper {

    private CustomerRestMapper() {
    }

    public static RegisterCustomerCommand toCommand(RegisterCustomerRequest request) {
        return new RegisterCustomerCommand(request.documentType(), request.documentNumber(), request.firstName(),
                request.lastName(), request.email(), request.phone(), request.monthlyIncome());
    }

    public static CustomerResponse toResponse(CustomerView view) {
        return new CustomerResponse(view.id(), view.documentType(), view.documentNumber(), view.firstName(),
                view.lastName(), view.fullName(), view.email(), view.phone(), view.monthlyIncome(), view.currency());
    }
}
