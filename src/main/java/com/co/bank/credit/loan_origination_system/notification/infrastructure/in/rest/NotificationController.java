package com.co.bank.credit.loan_origination_system.notification.infrastructure.in.rest;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@Tag(name = "Notificaciones", description = "Avisos enviados al cliente a partir de los eventos de Kafka")
public interface NotificationController {

    @Operation(summary = "Consultar notificaciones de una solicitud",
            description = "RF-20. Las genera el consumidor de Kafka; con Kafka apagado la lista queda vacía.")
    @ApiResponse(responseCode = "200", description = "Notificaciones enviadas")
    @GetMapping(value = "/{id}/notifications", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<List<NotificationResponse>>> findByLoanApplication(@PathVariable UUID id);
}
