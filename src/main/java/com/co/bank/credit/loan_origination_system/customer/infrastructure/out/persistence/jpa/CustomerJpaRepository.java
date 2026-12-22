package com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, UUID> {

    boolean existsByDocumentTypeAndDocumentNumber(String documentType, String documentNumber);

    Optional<CustomerJpaEntity> findByDocumentTypeAndDocumentNumber(String documentType, String documentNumber);
}
