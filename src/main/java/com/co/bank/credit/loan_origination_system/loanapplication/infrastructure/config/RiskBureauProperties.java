package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;

/**
 * Central de riesgo, leída de {@code app.risk-bureau.*}.
 *
 * @param mode           {@code simulated} (en proceso, por defecto) o {@code rest} (servicio HTTP)
 * @param baseUrl        URL base de la central cuando {@code mode=rest}
 * @param connectTimeout tiempo máximo para establecer la conexión
 * @param readTimeout    tiempo máximo de espera de la respuesta
 */
@ConfigurationProperties(prefix = "app.risk-bureau")
public record RiskBureauProperties(String mode, URI baseUrl, Duration connectTimeout, Duration readTimeout) {
}
