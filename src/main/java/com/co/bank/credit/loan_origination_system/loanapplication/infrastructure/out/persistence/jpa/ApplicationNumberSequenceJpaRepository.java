package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ApplicationNumberSequenceJpaRepository
        extends JpaRepository<ApplicationNumberSequenceJpaEntity, Integer> {

    /** Bloquea la fila del año para que dos solicitudes simultáneas no tomen el mismo número. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ApplicationNumberSequenceJpaEntity s where s.year = :year")
    Optional<ApplicationNumberSequenceJpaEntity> findForUpdate(@Param("year") Integer year);
}
