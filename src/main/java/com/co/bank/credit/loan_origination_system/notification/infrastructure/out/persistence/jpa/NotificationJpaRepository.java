package com.co.bank.credit.loan_origination_system.notification.infrastructure.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {

    List<NotificationJpaEntity> findByLoanApplicationIdOrderByOccurredOnAsc(UUID loanApplicationId);
}
