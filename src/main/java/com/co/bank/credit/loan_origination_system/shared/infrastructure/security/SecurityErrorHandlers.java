package com.co.bank.credit.loan_origination_system.shared.infrastructure.security;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.CurrentTrace;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.exception.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.Instant;

/**
 * Respuestas 401 y 403 con el mismo formato {@link ErrorResponse} del resto de la API (incluido el traceId).
 * <p>
 * Antes de escribir el cuerpo se delega en los manejadores estándar de Spring Security, que agregan el header
 * {@code WWW-Authenticate: Bearer ...} que exige el estándar (RFC 6750) e indican por qué se rechazó el token.
 */
@Component
public class SecurityErrorHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityErrorHandlers.class);

    private final AuthenticationEntryPoint bearerEntryPoint = new BearerTokenAuthenticationEntryPoint();
    private final AccessDeniedHandler bearerAccessDenied = new BearerTokenAccessDeniedHandler();
    private final JsonMapper jsonMapper;
    private final CurrentTrace currentTrace;

    public SecurityErrorHandlers(JsonMapper jsonMapper, CurrentTrace currentTrace) {
        this.jsonMapper = jsonMapper;
        this.currentTrace = currentTrace;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException exception) throws IOException, ServletException {
        log.info("Rejected unauthenticated request {} {}: {}", request.getMethod(), request.getRequestURI(),
                exception.getMessage());
        bearerEntryPoint.commence(request, response, exception);
        write(request, response, HttpStatus.UNAUTHORIZED, "Se requiere un token de acceso válido");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException exception) throws IOException, ServletException {
        log.info("Denied {} {}: the caller's roles do not allow it", request.getMethod(), request.getRequestURI());
        bearerAccessDenied.handle(request, response, exception);
        write(request, response, HttpStatus.FORBIDDEN, "Su rol no tiene permiso para esta operación");
    }

    private void write(HttpServletRequest request, HttpServletResponse response, HttpStatus status, String message)
            throws IOException {
        ErrorResponse body = new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), null,
                message, request.getRequestURI(), null, currentTrace.traceId().orElse(null));
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        jsonMapper.writeValue(response.getOutputStream(), body);
    }
}
