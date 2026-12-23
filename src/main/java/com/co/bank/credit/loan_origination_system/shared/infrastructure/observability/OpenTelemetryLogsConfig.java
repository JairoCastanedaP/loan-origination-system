package com.co.bank.credit.loan_origination_system.shared.infrastructure.observability;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Envía los logs por OTLP (a Loki, en el stack de Grafana), además de escribirlos en la consola.
 * <p>
 * Spring Boot configura el exportador de logs, pero el puente desde Logback lo pone la aplicación: este
 * appender toma cada evento de log, le agrega el traceId y el spanId del span activo y lo entrega al SDK de
 * OpenTelemetry. Así, desde una traza en Grafana se salta a los logs que produjo esa misma petición.
 * <p>
 * Solo se activa si la exportación de logs está encendida ({@code OTLP_EXPORT_ENABLED=true}).
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "management.logging.export.otlp.enabled", havingValue = "true")
public class OpenTelemetryLogsConfig {

    private static final String APPENDER_NAME = "OTEL";

    @Bean
    InitializingBean openTelemetryLogAppender(OpenTelemetry openTelemetry) {
        return () -> {
            LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
            Logger root = context.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
            if (root.getAppender(APPENDER_NAME) == null) {
                OpenTelemetryAppender appender = new OpenTelemetryAppender();
                appender.setName(APPENDER_NAME);
                appender.setContext(context);
                // Nombre del hilo y valores del MDC como atributos del log (útiles para filtrar en Loki)
                appender.setCaptureExperimentalAttributes(true);
                appender.setCaptureMdcAttributes("*");
                appender.start();
                root.addAppender(appender);
            }
            OpenTelemetryAppender.install(openTelemetry);
        };
    }
}
