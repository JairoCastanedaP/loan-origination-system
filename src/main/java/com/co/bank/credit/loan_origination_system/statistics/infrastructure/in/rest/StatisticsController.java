package com.co.bank.credit.loan_origination_system.statistics.infrastructure.in.rest;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@Tag(name = "Estadísticas", description = "Indicadores de las solicitudes de crédito")
public interface StatisticsController {

    @Operation(summary = "Consultar estadísticas",
            description = "RF-22. Solicitudes por estado y producto, tasa de aprobación, monto promedio, "
                    + "tiempo promedio de respuesta y motivos de rechazo.")
    @ApiResponse(responseCode = "200", description = "Estadísticas calculadas")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Response<StatisticsResponse>> getStatistics();
}
