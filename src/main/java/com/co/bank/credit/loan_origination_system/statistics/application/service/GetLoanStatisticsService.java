package com.co.bank.credit.loan_origination_system.statistics.application.service;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.model.CreditProductView;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductQueryPort;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductId;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.LoanApplicationView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationQueryPort;
import com.co.bank.credit.loan_origination_system.statistics.application.port.in.GetLoanStatisticsUseCase;
import com.co.bank.credit.loan_origination_system.statistics.application.port.in.model.LoanStatisticsView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Calcula las estadísticas a partir de las vistas de las solicitudes. Es una consulta de solo lectura:
 * no modifica ningún agregado.
 */
public class GetLoanStatisticsService implements GetLoanStatisticsUseCase {

    private final LoanApplicationQueryPort loanApplicationQueryPort;
    private final CreditProductQueryPort creditProductQueryPort;

    public GetLoanStatisticsService(LoanApplicationQueryPort loanApplicationQueryPort,
                                    CreditProductQueryPort creditProductQueryPort) {
        this.loanApplicationQueryPort = Objects.requireNonNull(loanApplicationQueryPort,
                "loanApplicationQueryPort cannot be null");
        this.creditProductQueryPort = Objects.requireNonNull(creditProductQueryPort,
                "creditProductQueryPort cannot be null");
    }

    @Override
    public LoanStatisticsView getStatistics() {
        List<LoanApplicationView> applications = loanApplicationQueryPort.findAllViews();

        Map<String, Long> byStatus = applications.stream()
                .collect(Collectors.groupingBy(LoanApplicationView::status, TreeMap::new, Collectors.counting()));
        Map<String, Long> byProduct = applications.stream()
                .collect(Collectors.groupingBy(a -> productName(a.creditProductId()), TreeMap::new,
                        Collectors.counting()));

        List<LoanApplicationView> decided = applications.stream().filter(a -> a.decision() != null).toList();
        long approved = decided.stream().filter(a -> a.decision().approved()).count();
        long rejected = decided.size() - approved;

        BigDecimal approvalRate = decided.isEmpty() ? null
                : BigDecimal.valueOf(approved).divide(BigDecimal.valueOf(decided.size()), 4, RoundingMode.HALF_EVEN);
        BigDecimal averageAmount = applications.isEmpty() ? null
                : applications.stream().map(LoanApplicationView::requestedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(applications.size()), 2, RoundingMode.HALF_EVEN);
        BigDecimal averageResponseHours = decided.isEmpty() ? null
                : BigDecimal.valueOf(decided.stream()
                        .mapToLong(a -> Duration.between(a.createdAt(), a.decision().decidedAt()).toMinutes())
                        .average().orElse(0))
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_EVEN);
        Map<String, Long> rejectionReasons = decided.stream()
                .filter(a -> !a.decision().approved())
                .collect(Collectors.groupingBy(a -> a.decision().justification(), TreeMap::new,
                        Collectors.counting()));

        return new LoanStatisticsView(applications.size(), byStatus, byProduct, decided.size(), approved, rejected,
                approvalRate, averageAmount, averageResponseHours, rejectionReasons);
    }

    private String productName(UUID productId) {
        return creditProductQueryPort.findViewById(CreditProductId.of(productId))
                .map(CreditProductView::name)
                .orElse(productId.toString());
    }
}
