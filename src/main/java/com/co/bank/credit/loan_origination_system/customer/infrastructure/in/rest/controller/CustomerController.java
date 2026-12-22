package com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.dto.request.RegisterCustomerRequest;
import com.co.bank.credit.loan_origination_system.customer.infrastructure.in.rest.dto.response.CustomerResponse;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.IdResponse;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

/**
 * Contrato REST de clientes. La documentación de Swagger vive aquí y la implementación en
 * {@link CustomerControllerImpl}.
 */
@Tag(name = "Clientes", description = "Registro y consulta de clientes")
public interface CustomerController {

    @Operation(summary = "Registrar cliente", description = "RF-01. El documento no puede estar registrado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El documento ya está registrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<IdResponse>> register(@Valid @RequestBody RegisterCustomerRequest request,
                                                  @Parameter(hidden = true) HttpServletRequest httpRequest);

    @Operation(summary = "Consultar cliente por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<CustomerResponse>> findById(@PathVariable UUID id);

    @Operation(summary = "Consultar cliente por documento", description = "RF-02")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<CustomerResponse>> findByDocument(
            @Parameter(example = "CC") @RequestParam String documentType,
            @Parameter(example = "1020304750") @RequestParam String documentNumber);
}
