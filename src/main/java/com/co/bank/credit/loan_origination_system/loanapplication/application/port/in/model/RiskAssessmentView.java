package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.RecommendationReason;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.RiskAssessment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RiskAssessmentView(
        int score,
        BigDecimal monthlyInstallment,
        BigDecimal monthlyIncome,
        BigDecimal paymentCapacityRatio,
        String recommendation,
        List<String> reasons,
        Instant assessedAt) {

    public static RiskAssessmentView from(RiskAssessment assessment) {
        return new RiskAssessmentView(
                assessment.score().getValue(),
                assessment.monthlyInstallment().getAmount(),
                assessment.monthlyIncome().getAmount(),
                assessment.paymentCapacityRatio(),
                assessment.recommendation().name(),
                assessment.reasons().stream().map(RecommendationReason::name).toList(),
                assessment.assessedAt());
    }
}
