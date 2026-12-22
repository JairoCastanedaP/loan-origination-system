package com.co.bank.credit.loan_origination_system.survey.infrastructure.out.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SurveyJpaRepository extends JpaRepository<SurveyJpaEntity, UUID> {

    boolean existsByLoanApplicationId(UUID loanApplicationId);
}
