package com.co.bank.credit.loan_origination_system.shared.application.port.in.model;

import java.time.Duration;
import java.util.List;

/**
 * Resultado de una pasada del relay.
 *
 * @param lags   por cada mensaje publicado, cuánto tardó desde que ocurrió el evento hasta llegar al broker
 * @param failed mensajes que el broker no confirmó en esta pasada (siguen pendientes)
 */
public record RelayResult(List<Duration> lags, int failed) {

    public RelayResult {
        lags = List.copyOf(lags);
    }

    public int published() {
        return lags.size();
    }
}
