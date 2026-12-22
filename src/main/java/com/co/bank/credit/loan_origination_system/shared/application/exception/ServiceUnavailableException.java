package com.co.bank.credit.loan_origination_system.shared.application.exception;

/**
 * Un servicio externo del que depende el caso de uso no está disponible en este momento; la operación no
 * se aplicó y se puede reintentar. La API responde 503 con el código de la excepción.
 */
public class ServiceUnavailableException extends ApplicationException {

    private final String code;

    public ServiceUnavailableException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
