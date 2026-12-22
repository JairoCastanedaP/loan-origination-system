package com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common;

/**
 * Rutas base de la API REST v1.
 */
public final class ApiPaths {

    public static final String V1 = "/api/v1";
    public static final String CUSTOMERS = V1 + "/customers";
    public static final String CREDIT_PRODUCTS = V1 + "/credit-products";
    public static final String LOAN_APPLICATIONS = V1 + "/loan-applications";
    public static final String SURVEYS = V1 + "/surveys";
    public static final String STATISTICS = V1 + "/statistics";

    private ApiPaths() {
    }
}
