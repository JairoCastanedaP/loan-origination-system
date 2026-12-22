package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.scheduler;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.ExpireOverdueLoanApplicationsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Adaptador de entrada programado: vence las solicitudes observadas que superaron el plazo de
 * subsanación (RF-13, RN-08). La frecuencia está en {@code app.jobs.expire-overdue.cron}.
 */
@Component
public class ExpireOverdueLoanApplicationsJob {

    private static final Logger log = LoggerFactory.getLogger(ExpireOverdueLoanApplicationsJob.class);

    private final ExpireOverdueLoanApplicationsUseCase expireOverdueLoanApplicationsUseCase;

    public ExpireOverdueLoanApplicationsJob(ExpireOverdueLoanApplicationsUseCase expireOverdueLoanApplicationsUseCase) {
        this.expireOverdueLoanApplicationsUseCase = expireOverdueLoanApplicationsUseCase;
    }

    @Scheduled(cron = "${app.jobs.expire-overdue.cron}", zone = "${app.time-zone}")
    public void run() {
        int expired = expireOverdueLoanApplicationsUseCase.expireOverdue();
        log.info("Job de vencimiento: {} solicitud(es) vencida(s)", expired);
    }
}
