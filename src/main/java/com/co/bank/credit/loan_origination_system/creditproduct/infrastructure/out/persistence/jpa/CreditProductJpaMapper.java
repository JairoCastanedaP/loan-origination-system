package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProduct;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductId;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductType;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.InterestRate;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.RequirementType;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.Term;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.stream.Collectors;

final class CreditProductJpaMapper {

    private CreditProductJpaMapper() {
    }

    static CreditProductJpaEntity toEntity(CreditProduct product) {
        CreditProductJpaEntity entity = new CreditProductJpaEntity();
        entity.id = product.getId().getValue();
        entity.name = product.getName();
        entity.type = product.getType().name();
        entity.annualInterestRate = product.getInterestRate().getAnnualPercentage();
        entity.minAmount = product.getMinAmount().getAmount();
        entity.maxAmount = product.getMaxAmount().getAmount();
        entity.minTermMonths = product.getMinTerm().getMonths();
        entity.maxTermMonths = product.getMaxTerm().getMonths();
        entity.studyFee = product.getStudyFee().getAmount();
        entity.requiredRequirements = product.getRequiredRequirements().stream().map(RequirementType::name)
                .collect(Collectors.toCollection(HashSet::new));
        entity.active = product.isActive();
        return entity;
    }

    static CreditProduct toDomain(CreditProductJpaEntity entity) {
        return CreditProduct.reconstitute(
                CreditProductId.of(entity.id),
                entity.name,
                CreditProductType.of(entity.type),
                InterestRate.ofAnnualPercentage(entity.annualInterestRate),
                Money.of(entity.minAmount),
                Money.of(entity.maxAmount),
                Term.ofMonths(entity.minTermMonths),
                Term.ofMonths(entity.maxTermMonths),
                Money.of(entity.studyFee),
                entity.requiredRequirements.stream().map(RequirementType::of)
                        .collect(Collectors.toCollection(() -> EnumSet.noneOf(RequirementType.class))),
                entity.active);
    }
}
