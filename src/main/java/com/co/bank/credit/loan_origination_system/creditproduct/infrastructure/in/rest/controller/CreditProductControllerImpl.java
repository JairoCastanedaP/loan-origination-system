package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.CreateCreditProductUseCase;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.FindCreditProductByIdUseCase;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.query.FindCreditProductByIdQuery;
import com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.dto.request.CreateCreditProductRequest;
import com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.dto.response.CreditProductResponse;
import com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.mapper.CreditProductRestMapper;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.ApiPaths;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.IdResponse;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.controller.GenericController;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.CREDIT_PRODUCTS)
public class CreditProductControllerImpl extends GenericController implements CreditProductController {

    private final CreateCreditProductUseCase createCreditProductUseCase;
    private final FindCreditProductByIdUseCase findCreditProductByIdUseCase;

    public CreditProductControllerImpl(CreateCreditProductUseCase createCreditProductUseCase,
                                       FindCreditProductByIdUseCase findCreditProductByIdUseCase) {
        this.createCreditProductUseCase = createCreditProductUseCase;
        this.findCreditProductByIdUseCase = findCreditProductByIdUseCase;
    }

    @Override
    public ResponseEntity<Response<IdResponse>> create(CreateCreditProductRequest request,
                                                       HttpServletRequest httpRequest) {
        UUID id = createCreditProductUseCase.create(CreditProductRestMapper.toCommand(request));
        return created(id, new IdResponse(id), httpRequest);
    }

    @Override
    public ResponseEntity<Response<CreditProductResponse>> findById(UUID id) {
        return ok(CreditProductRestMapper.toResponse(
                findCreditProductByIdUseCase.findById(new FindCreditProductByIdQuery(id))));
    }
}
