package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.config;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditPolicy;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/**
 * Parámetros de la política de crédito leídos de {@code app.credit-policy.*} (RN-05 a RN-08).
 */
@ConfigurationProperties(prefix = "app.credit-policy")
public record CreditPolicyProperties(
        int minimumScore,
        BigDecimal maxPaymentCapacityRatio,
        BigDecimal committeeThreshold,
        int remediationDays) {

    public CreditPolicy toPolicy() {
        return new CreditPolicy(minimumScore, maxPaymentCapacityRatio, Money.of(committeeThreshold), remediationDays);
    }
}
