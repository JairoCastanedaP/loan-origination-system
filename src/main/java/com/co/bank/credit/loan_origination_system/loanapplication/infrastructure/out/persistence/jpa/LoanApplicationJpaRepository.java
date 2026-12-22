package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface LoanApplicationJpaRepository extends JpaRepository<LoanApplicationJpaEntity, UUID> {

    boolean existsByCustomerIdAndCreditProductIdAndStatusNotIn(UUID customerId, UUID creditProductId,
                                                                Collection<String> statuses);

    List<LoanApplicationJpaEntity> findAllByStatus(String status);
}
