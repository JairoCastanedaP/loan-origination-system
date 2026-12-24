package com.co.bank.credit.loan_origination_system.api;

import org.springframework.security.test.context.support.WithMockUser;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Ejecuta la prueba autenticada como un usuario con todos los roles de la API.
 * <p>
 * Las pruebas funcionales recorren el flujo completo (cliente, analista, comité y administrador) en una sola prueba;
 * los permisos por rol se prueban aparte, en {@code SecurityApiTest}.
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@WithMockUser(username = WithAllApiRoles.USERNAME, roles = {"CUSTOMER", "ANALYST", "COMMITTEE", "ADMIN"})
public @interface WithAllApiRoles {

    String USERNAME = "analista-01";
}
