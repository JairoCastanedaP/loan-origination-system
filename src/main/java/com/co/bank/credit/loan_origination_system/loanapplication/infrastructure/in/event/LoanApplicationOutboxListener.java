package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.in.event;

import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.messaging.LoanApplicationEventMessage;
import com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.messaging.LoanApplicationEventMessageMapper;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.EnqueueOutboxMessageUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.command.EnqueueOutboxMessageCommand;
import com.co.bank.credit.loan_origination_system.shared.domain.kernel.DomainEvent;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.TraceContextPropagation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Adaptador de entrada: escucha los eventos de dominio de la solicitud y los guarda en el outbox como
 * mensajes de integración ({@link LoanApplicationEventMessage} en JSON).
 * <p>
 * Corre de forma síncrona dentro de la transacción del caso de uso, igual que el seguimiento de estados:
 * si el caso de uso falla y se revierte, el mensaje tampoco queda. Nada sale hacia el broker aquí; lo publica
 * después el relay del outbox. Antes el envío a Kafka ocurría en este punto, antes del commit, y las trazas
 * mostraron el riesgo de la doble escritura.
 */
@Component
@ConditionalOnExpression("'${app.messaging.broker:kafka}' != 'none'")
public class LoanApplicationOutboxListener {

    private final EnqueueOutboxMessageUseCase enqueueOutboxMessageUseCase;
    private final JsonMapper jsonMapper;
    private final TraceContextPropagation traces;
    private final String destination;

    public LoanApplicationOutboxListener(EnqueueOutboxMessageUseCase enqueueOutboxMessageUseCase,
                                         JsonMapper jsonMapper, TraceContextPropagation traces,
                                         @Value("${app.messaging.destinations.loan-application-events}")
                                         String destination) {
        this.enqueueOutboxMessageUseCase = enqueueOutboxMessageUseCase;
        this.jsonMapper = jsonMapper;
        this.traces = traces;
        this.destination = destination;
    }

    @EventListener
    public void on(DomainEvent event) {
        LoanApplicationEventMessageMapper.toMessage(event).ifPresent(message ->
                enqueueOutboxMessageUseCase.enqueue(new EnqueueOutboxMessageCommand(message.eventId(), destination,
                        message.loanApplicationId().toString(), message.eventType(),
                        jsonMapper.writeValueAsString(message), traces.currentTraceParent(), message.occurredOn())));
    }
}
