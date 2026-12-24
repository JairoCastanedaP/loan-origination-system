package com.co.bank.credit.loan_origination_system.shared.infrastructure.web.exception;

import com.co.bank.credit.loan_origination_system.shared.application.exception.InvalidCommandException;
import com.co.bank.credit.loan_origination_system.shared.application.exception.ResourceAlreadyExistsException;
import com.co.bank.credit.loan_origination_system.shared.application.exception.ResourceNotFoundException;
import com.co.bank.credit.loan_origination_system.shared.application.exception.ServiceUnavailableException;
import com.co.bank.credit.loan_origination_system.shared.domain.exception.BusinessRuleException;
import com.co.bank.credit.loan_origination_system.shared.domain.exception.DomainException;
import com.co.bank.credit.loan_origination_system.shared.domain.exception.InsufficientAuthorityException;
import jakarta.servlet.http.HttpServletRequest;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.CurrentTrace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduce las excepciones de cada capa a respuestas HTTP:
 * <ul>
 *   <li>400: datos de entrada inválidos (DTO, Command o Value Object).</li>
 *   <li>404: recurso inexistente.</li>
 *   <li>405: método HTTP no permitido en la ruta.</li>
 *   <li>409: recurso duplicado.</li>
 *   <li>422: regla de negocio incumplida, con su código (RN-xx).</li>
 *   <li>503: un servicio externo (por ejemplo, la central de riesgo) no está disponible; se puede reintentar.</li>
 * </ul>
 * Cada error lleva el {@code traceId} de la petición para encontrar su traza y sus logs.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final CurrentTrace currentTrace;

    public GlobalExceptionHandler(CurrentTrace currentTrace) {
        this.currentTrace = currentTrace;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, null, "Error de validación en los datos enviados", request, fieldErrors);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                            HttpServletRequest request) {
        String message = "El parámetro '%s' tiene un formato inválido: '%s'".formatted(ex.getName(), ex.getValue());
        return build(HttpStatus.BAD_REQUEST, null, message, request, null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex,
                                                                HttpServletRequest request) {
        String message = "Falta el parámetro obligatorio '%s'".formatted(ex.getParameterName());
        return build(HttpStatus.BAD_REQUEST, null, message, request, null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex,
                                                          HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, null, "El cuerpo de la solicitud JSON es inválido o está mal formado",
                request, null);
    }

    @ExceptionHandler(InvalidCommandException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCommand(InvalidCommandException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, null, ex.getMessage(), request, null);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, null, ex.getMessage(), request, null);
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ResourceAlreadyExistsException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, null, ex.getMessage(), request, null);
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleServiceUnavailable(ServiceUnavailableException ex,
                                                                  HttpServletRequest request) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, ex.getCode(), ex.getMessage(), request, null);
    }

    /** Regla de negocio sobre quién puede hacer qué (RN-07b): el rol alcanza para la ruta, pero no para este caso. */
    @ExceptionHandler(InsufficientAuthorityException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientAuthority(InsufficientAuthorityException ex,
                                                                     HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, ex.getRuleCode(), ex.getMessage(), request, null);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException ex, HttpServletRequest request) {
        return build(HttpStatus.UNPROCESSABLE_CONTENT, ex.getRuleCode(), ex.getMessage(), request, null);
    }

    /**
     * Valores inválidos detectados por los Value Objects o por las invariantes de una entidad.
     */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomain(DomainException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, null, ex.getMessage(), request, null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, null, "Ruta no encontrada", request, null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                  HttpServletRequest request) {
        String message = "El método %s no está permitido en esta ruta".formatted(ex.getMethod());
        return build(HttpStatus.METHOD_NOT_ALLOWED, null, message, request, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, null, "Ocurrió un error interno inesperado en el servidor",
                request, null);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String code, String message,
                                                HttpServletRequest request, Map<String, String> fieldErrors) {
        ErrorResponse body = new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(), code,
                message, request.getRequestURI(), fieldErrors, currentTrace.traceId().orElse(null));
        return ResponseEntity.status(status).body(body);
    }
}
