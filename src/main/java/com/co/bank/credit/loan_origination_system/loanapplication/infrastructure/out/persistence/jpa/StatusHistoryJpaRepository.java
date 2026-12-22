package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StatusHistoryJpaRepository extends JpaRepository<StatusHistoryJpaEntity, UUID> {

    List<StatusHistoryJpaEntity> findByLoanApplicationIdOrderByOccurredOnAsc(UUID loanApplicationId);
}
