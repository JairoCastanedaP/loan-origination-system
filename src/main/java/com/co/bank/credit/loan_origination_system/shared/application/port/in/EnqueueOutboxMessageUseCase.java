package com.co.bank.credit.loan_origination_system.shared.application.port.in;

import com.co.bank.credit.loan_origination_system.shared.application.port.in.command.EnqueueOutboxMessageCommand;

/**
 * Guarda un mensaje de integración en el outbox. Corre dentro de la transacción del caso de uso que
 * produjo el evento: si esa transacción se revierte, el mensaje tampoco queda.
 */
@FunctionalInterface
public interface EnqueueOutboxMessageUseCase {

    void enqueue(EnqueueOutboxMessageCommand command);
}
