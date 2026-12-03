package com.co.bank.credit.loan_origination_system.shared.infrastructure.web.controller;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Utilidades comunes de los controladores: 200 con datos, 201 con cabecera {@code Location} y 204.
 */
public abstract class GenericController {

    protected <T> ResponseEntity<Response<T>> ok(T data) {
        return ResponseEntity.ok(Response.ok(data));
    }

    /**
     * 201 Created con la URI del recurso nuevo: la ruta de la petición más {@code /{id}}.
     */
    protected <T> ResponseEntity<Response<T>> created(Object id, T data, HttpServletRequest request) {
        URI location = ServletUriComponentsBuilder.fromRequestUri(request)
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).body(Response.of(HttpStatus.CREATED, "Created", data));
    }

    /**
     * 201 Created sin cabecera {@code Location}, para recursos que no tienen consulta propia.
     */
    protected <T> ResponseEntity<Response<T>> created(T data) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Response.of(HttpStatus.CREATED, "Created", data));
    }

    protected ResponseEntity<Void> noContent() {
        return ResponseEntity.noContent().build();
    }
}
