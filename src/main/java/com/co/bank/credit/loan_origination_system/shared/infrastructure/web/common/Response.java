package com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.time.Instant;

/**
 * Sobre común de las respuestas exitosas de la API: {@code { header, data }}.
 */
@Schema(name = "Response", description = "Respuesta estándar de la API")
public record Response<T>(Header header, T data) {

    public static <T> Response<T> of(HttpStatus status, String message, T data) {
        return new Response<>(new Header(status.value(), message, Instant.now()), data);
    }

    public static <T> Response<T> ok(T data) {
        return of(HttpStatus.OK, "OK", data);
    }
}
