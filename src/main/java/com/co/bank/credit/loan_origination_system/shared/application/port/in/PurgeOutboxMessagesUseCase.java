package com.co.bank.credit.loan_origination_system.shared.application.port.in;

import java.time.Duration;

/**
 * Borra los mensajes ya publicados con más antigüedad que {@code retention}, para que la tabla no crezca
 * sin límite. Los pendientes nunca se borran.
 */
@FunctionalInterface
public interface PurgeOutboxMessagesUseCase {

    int purge(Duration retention);
}
