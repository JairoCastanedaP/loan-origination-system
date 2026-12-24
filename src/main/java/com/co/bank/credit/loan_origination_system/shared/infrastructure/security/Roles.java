package com.co.bank.credit.loan_origination_system.shared.infrastructure.security;

/**
 * Roles de la API. Son los mismos nombres en todos los proveedores de identidad ({@code customer}, {@code analyst},
 * {@code committee}, {@code admin}); dentro de la aplicación viajan como autoridades {@code ROLE_*}.
 */
public final class Roles {

    public static final String CUSTOMER = "CUSTOMER";
    public static final String ANALYST = "ANALYST";
    public static final String COMMITTEE = "COMMITTEE";
    public static final String ADMIN = "ADMIN";

    public static final String PREFIX = "ROLE_";

    private Roles() {
    }
}
