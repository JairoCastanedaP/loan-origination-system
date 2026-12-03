package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.controller;

import com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.dto.request.CreateCreditProductRequest;
import com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.in.rest.dto.response.CreditProductResponse;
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

import java.util.UUID;

@Tag(name = "Productos de crédito", description = "Condiciones de los productos: tasa, montos, plazos y requisitos")
public interface CreditProductController {

    @Operation(summary = "Crear producto de crédito", description = "RF-03")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado y activo"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o rangos inconsistentes",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<IdResponse>> create(@Valid @RequestBody CreateCreditProductRequest request,
                                                @Parameter(hidden = true) HttpServletRequest httpRequest);

    @Operation(summary = "Consultar producto de crédito")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<CreditProductResponse>> findById(@PathVariable UUID id);
}
