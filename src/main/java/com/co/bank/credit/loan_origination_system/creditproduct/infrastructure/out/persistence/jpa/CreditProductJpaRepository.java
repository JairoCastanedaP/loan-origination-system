package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CreditProductJpaRepository extends JpaRepository<CreditProductJpaEntity, UUID> {
}
