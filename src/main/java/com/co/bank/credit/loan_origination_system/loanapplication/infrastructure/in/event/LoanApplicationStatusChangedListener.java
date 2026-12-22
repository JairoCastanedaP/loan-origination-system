package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.event;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.RecordStatusChangeUseCase;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.command.RecordStatusChangeCommand;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationStatusChanged;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Adaptador de entrada: escucha el evento de dominio publicado como evento de Spring y lo registra
 * en el seguimiento de la solicitud (RF-19).
 */
@Component
public class LoanApplicationStatusChangedListener {

    private final RecordStatusChangeUseCase recordStatusChangeUseCase;

    public LoanApplicationStatusChangedListener(RecordStatusChangeUseCase recordStatusChangeUseCase) {
        this.recordStatusChangeUseCase = recordStatusChangeUseCase;
    }

    @EventListener
    public void on(LoanApplicationStatusChanged event) {
        recordStatusChangeUseCase.record(new RecordStatusChangeCommand(event.applicationId(),
                event.applicationNumber(), event.from().name(), event.to().name(), event.occurredOn()));
    }
}
