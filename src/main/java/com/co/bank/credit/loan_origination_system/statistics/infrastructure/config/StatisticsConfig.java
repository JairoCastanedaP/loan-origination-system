package com.co.bank.credit.loan_origination_system.statistics.infrastructure.config;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductQueryPort;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.LoanApplicationQueryPort;
import com.co.bank.credit.loan_origination_system.statistics.application.port.in.GetLoanStatisticsUseCase;
import com.co.bank.credit.loan_origination_system.statistics.application.service.GetLoanStatisticsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StatisticsConfig {

    @Bean
    GetLoanStatisticsUseCase getLoanStatisticsUseCase(LoanApplicationQueryPort loanApplicationQueryPort,
                                                      CreditProductQueryPort creditProductQueryPort) {
        return new GetLoanStatisticsService(loanApplicationQueryPort, creditProductQueryPort);
    }
}
