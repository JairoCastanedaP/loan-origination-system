package com.co.bank.credit.loan_origination_system.shared.infrastructure.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Devuelve el traceId en el header {@value #HEADER} de todas las respuestas.
 * <p>
 * Así quien consume la API (un frontend, soporte, otro equipo) puede reportar "falló la petición con traceId
 * 4bf92f35…" y con ese valor se encuentran en Grafana la traza completa y todos sus logs. Hacia otros servicios
 * el contexto viaja con el estándar W3C ({@code traceparent}), que agregan solos el RestClient y Kafka.
 * <p>
 * Corre justo después del filtro de observación de Spring (que abre el span de la petición HTTP).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class TraceIdResponseFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Trace-Id";

    private final CurrentTrace currentTrace;

    public TraceIdResponseFilter(CurrentTrace currentTrace) {
        this.currentTrace = currentTrace;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        currentTrace.traceId().ifPresent(traceId -> response.setHeader(HEADER, traceId));
        chain.doFilter(request, response);
    }
}
