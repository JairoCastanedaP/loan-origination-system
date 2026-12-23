package com.co.bank.credit.loan_origination_system.shared.application.exception;

/**
 * El broker de mensajería no confirmó la publicación de un mensaje. El mensaje sigue en el outbox y se
 * vuelve a intentar.
 */
public class MessagePublicationException extends ApplicationException {

    public MessagePublicationException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
