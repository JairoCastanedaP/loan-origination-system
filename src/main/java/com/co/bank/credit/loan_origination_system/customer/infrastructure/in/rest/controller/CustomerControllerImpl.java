package com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.customer.application.port.in.FindCustomerByDocumentUseCase;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.FindCustomerByIdUseCase;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.RegisterCustomerUseCase;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.query.FindCustomerByDocumentQuery;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.query.FindCustomerByIdQuery;
import com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.dto.request.RegisterCustomerRequest;
import com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.dto.response.CustomerResponse;
import com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.mapper.CustomerRestMapper;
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
@RequestMapping(ApiPaths.CUSTOMERS)
public class CustomerControllerImpl extends GenericController implements CustomerController {

    private final RegisterCustomerUseCase registerCustomerUseCase;
    private final FindCustomerByIdUseCase findCustomerByIdUseCase;
    private final FindCustomerByDocumentUseCase findCustomerByDocumentUseCase;

    public CustomerControllerImpl(RegisterCustomerUseCase registerCustomerUseCase,
                                  FindCustomerByIdUseCase findCustomerByIdUseCase,
                                  FindCustomerByDocumentUseCase findCustomerByDocumentUseCase) {
        this.registerCustomerUseCase = registerCustomerUseCase;
        this.findCustomerByIdUseCase = findCustomerByIdUseCase;
        this.findCustomerByDocumentUseCase = findCustomerByDocumentUseCase;
    }

    @Override
    public ResponseEntity<Response<IdResponse>> register(RegisterCustomerRequest request,
                                                         HttpServletRequest httpRequest) {
        UUID id = registerCustomerUseCase.register(CustomerRestMapper.toCommand(request));
        return created(id, new IdResponse(id), httpRequest);
    }

    @Override
    public ResponseEntity<Response<CustomerResponse>> findById(UUID id) {
        return ok(CustomerRestMapper.toResponse(findCustomerByIdUseCase.findById(new FindCustomerByIdQuery(id))));
    }

    @Override
    public ResponseEntity<Response<CustomerResponse>> findByDocument(String documentType, String documentNumber) {
        return ok(CustomerRestMapper.toResponse(findCustomerByDocumentUseCase.findByDocument(
                new FindCustomerByDocumentQuery(documentType, documentNumber))));
    }
}
