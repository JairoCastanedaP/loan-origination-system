package com.co.bank.credit.loan_origination_system.notification.application.port.in;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.command.RegisterNotificationCommand;

/**
 * RF-20: notifica al cliente un cambio relevante de su solicitud. Es idempotente: si el mismo evento
 * llega dos veces (reentrega del broker), la segunda vez no se notifica de nuevo.
 */
@FunctionalInterface
public interface RegisterNotificationUseCase {

    /**
     * @return {@code true} si se envió la notificación; {@code false} si el evento ya se había procesado
     * o no se notifica al cliente
     */
    boolean register(RegisterNotificationCommand command);
}
