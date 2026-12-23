package com.co.bank.credit.loan_origination_system.shared.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Bandeja de salida (patrón Transactional Outbox). Se guarda en la misma base y transacción que los
 * agregados, así que el mensaje existe si y solo si el cambio de negocio se confirmó.
 */
public interface OutboxPort {

    void save(OutboxMessage message);

    /**
     * Los pendientes más antiguos primero, hasta {@code limit}. Con varias instancias de la API, cada una
     * toma filas distintas (en SQL: {@code FOR UPDATE SKIP LOCKED}), así nadie publica dos veces lo mismo.
     */
    List<OutboxMessage> findPending(int limit);

    void markPublished(UUID id, Instant publishedAt);

    void markFailed(UUID id, String error);

    long countPending();

    /** Borra los ya publicados antes de {@code before}; devuelve cuántos borró. */
    int deletePublishedBefore(Instant before);
}
