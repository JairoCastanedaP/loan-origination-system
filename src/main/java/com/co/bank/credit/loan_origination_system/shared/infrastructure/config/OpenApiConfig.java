package com.co.bank.credit.loan_origination_system.shared.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.context.annotation.Configuration;

/**
 * Información general de la API para Swagger. El servidor se toma de la petición, así funciona en cualquier puerto.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Loan Origination System API",
                version = "v1",
                description = "Originación de créditos: clientes, productos, solicitudes, evaluación de riesgo, "
                        + "decisión, plan de pagos, desembolso y encuesta de satisfacción.",
                license = @License(name = "Apache 2.0", url = "https://www.apache.org/licenses/LICENSE-2.0")),
        security = @SecurityRequirement(name = OpenApiConfig.BEARER))
@SecurityScheme(name = OpenApiConfig.BEARER, type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT",
        description = "Token de acceso emitido por Keycloak o por Spring Authorization Server (ver README, sección "
                + "Seguridad). Se pega aquí sin el prefijo Bearer.")
public class OpenApiConfig {

    static final String BEARER = "bearer-jwt";
}
