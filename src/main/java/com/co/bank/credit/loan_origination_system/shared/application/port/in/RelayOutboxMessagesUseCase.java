package com.co.bank.credit.loan_origination_system.shared.application.port.in;

import com.co.bank.credit.loan_origination_system.shared.application.port.in.model.RelayResult;

/**
 * Publica en el broker los mensajes pendientes del outbox, en el orden en que ocurrieron (relay).
 * Entrega "al menos una vez": si la API cae justo después de publicar y antes de marcar el mensaje, se
 * vuelve a enviar; los consumidores son idempotentes por el id del evento.
 */
@FunctionalInterface
public interface RelayOutboxMessagesUseCase {

    RelayResult relay(int batchSize);
}
