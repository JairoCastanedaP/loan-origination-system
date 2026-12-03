package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.mapper;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.command.CreateCreditProductCommand;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.model.CreditProductView;
import com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.dto.request.CreateCreditProductRequest;
import com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.dto.response.CreditProductResponse;

public final class CreditProductRestMapper {

    private CreditProductRestMapper() {
    }

    public static CreateCreditProductCommand toCommand(CreateCreditProductRequest request) {
        return new CreateCreditProductCommand(request.name(), request.type(), request.annualInterestRate(),
                request.minAmount(), request.maxAmount(), request.minTermMonths(), request.maxTermMonths(),
                request.studyFee(), request.requiredRequirements());
    }

    public static CreditProductResponse toResponse(CreditProductView view) {
        return new CreditProductResponse(view.id(), view.name(), view.type(), view.annualInterestRate(),
                view.minAmount(), view.maxAmount(), view.minTermMonths(), view.maxTermMonths(), view.studyFee(),
                view.requiredRequirements(), view.active());
    }
}
