package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox.jpa;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxMessageJpaRepository extends JpaRepository<OutboxMessageJpaEntity, UUID> {

    /**
     * {@code SELECT ... FOR UPDATE SKIP LOCKED}: bloquea las filas que toma esta instancia y salta las que ya
     * tomó otra. El lock timeout -2 es la forma de JPA/Hibernate de pedir SKIP LOCKED (PostgreSQL y MySQL 8).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2"))
    @Query("select o from OutboxMessageJpaEntity o where o.publishedAt is null order by o.occurredOn asc")
    List<OutboxMessageJpaEntity> findPendingForUpdate(Pageable page);

    long countByPublishedAtIsNull();

    @Modifying
    @Query("delete from OutboxMessageJpaEntity o where o.publishedAt is not null and o.publishedAt < :before")
    int deletePublishedBefore(@Param("before") Instant before);
}
