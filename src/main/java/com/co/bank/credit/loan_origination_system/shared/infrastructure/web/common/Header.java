package com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common;

import java.time.Instant;

/**
 * Metadatos de toda respuesta exitosa: código HTTP, mensaje y fecha.
 */
public record Header(int status, String message, Instant timestamp) {
}
