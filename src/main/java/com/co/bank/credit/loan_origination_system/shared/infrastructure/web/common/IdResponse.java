package com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(name = "IdResponse", description = "Identificador del recurso creado")
public record IdResponse(@Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6") UUID id) {
}
