package com.co.bank.credit.loan_origination_system.statistics.infrastructure.in.rest;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.ApiPaths;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.controller.GenericController;
import com.co.bank.credit.loan_origination_system.statistics.application.port.in.GetLoanStatisticsUseCase;
import com.co.bank.credit.loan_origination_system.statistics.application.port.in.model.LoanStatisticsView;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.STATISTICS)
public class StatisticsControllerImpl extends GenericController implements StatisticsController {

    private final GetLoanStatisticsUseCase getLoanStatisticsUseCase;

    public StatisticsControllerImpl(GetLoanStatisticsUseCase getLoanStatisticsUseCase) {
        this.getLoanStatisticsUseCase = getLoanStatisticsUseCase;
    }

    @Override
    public ResponseEntity<Response<StatisticsResponse>> getStatistics() {
        LoanStatisticsView v = getLoanStatisticsUseCase.getStatistics();
        return ok(new StatisticsResponse(v.totalApplications(), v.byStatus(), v.byProduct(), v.decided(),
                v.approved(), v.rejected(), v.approvalRate(), v.averageRequestedAmount(), v.averageResponseHours(),
                v.rejectionReasons()));
    }
}
