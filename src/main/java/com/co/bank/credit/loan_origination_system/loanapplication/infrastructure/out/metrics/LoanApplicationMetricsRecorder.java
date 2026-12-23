package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.metrics;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationStatus;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationApproved;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationDisbursed;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.event.LoanApplicationStatusChanged;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Métricas de negocio de las solicitudes, calculadas a partir de los eventos de dominio.
 * <p>
 * Las métricas técnicas (latencia HTTP, conexiones, JVM) las da Spring Boot solo; estas responden preguntas
 * del negocio: cuántas solicitudes se aprueban o se niegan, por qué montos y quién decide. El dominio no
 * conoce Micrometer: este adaptador escucha los eventos, igual que el publicador de Kafka.
 * <p>
 * En Prometheus/Grafana aparecen como:
 * <ul>
 *   <li>{@code loan_applications_transitions_total{from, to}}: cambios de estado. Con
 *       {@code to="APPROVED"} y {@code to="REJECTED"} sale la tasa de aprobación.</li>
 *   <li>{@code loan_applications_approved_amount_COP_sum/_count}: montos aprobados, por analista o comité.</li>
 *   <li>{@code loan_applications_disbursed_amount_COP_sum/_count}: montos desembolsados.</li>
 * </ul>
 */
@Component
public class LoanApplicationMetricsRecorder {

    static final String TRANSITIONS = "loan.applications.transitions";
    static final String APPROVED_AMOUNT = "loan.applications.approved.amount";
    static final String DISBURSED_AMOUNT = "loan.applications.disbursed.amount";
    private static final String CURRENCY = "COP";

    private final MeterRegistry registry;

    public LoanApplicationMetricsRecorder(MeterRegistry registry) {
        this.registry = registry;
        registerAtZero();
    }

    /**
     * Crea todas las series en cero al arrancar (buena práctica de Prometheus). Si un contador aparece por
     * primera vez ya con valor 1, {@code increase()} no ve ese primer incremento y los paneles subestiman.
     * Se registran solo las transiciones válidas de la máquina de estados del dominio.
     */
    private void registerAtZero() {
        for (LoanApplicationStatus from : LoanApplicationStatus.values()) {
            for (LoanApplicationStatus to : from.allowedTransitions()) {
                transitions(from, to);
            }
        }
        approvedAmount(false);
        approvedAmount(true);
        disbursedAmount();
    }

    @EventListener
    public void on(LoanApplicationStatusChanged event) {
        transitions(event.from(), event.to()).increment();
    }

    @EventListener
    public void on(LoanApplicationApproved event) {
        approvedAmount(event.byCommittee()).record(event.amount().getAmount().doubleValue());
    }

    @EventListener
    public void on(LoanApplicationDisbursed event) {
        disbursedAmount().record(event.amount().getAmount().doubleValue());
    }

    // Micrometer devuelve el mismo medidor si ya existe con ese nombre y etiquetas

    private Counter transitions(LoanApplicationStatus from, LoanApplicationStatus to) {
        return Counter.builder(TRANSITIONS)
                .description("Cambios de estado de las solicitudes de crédito")
                .tag("from", from.name())
                .tag("to", to.name())
                .register(registry);
    }

    private DistributionSummary approvedAmount(boolean byCommittee) {
        return DistributionSummary.builder(APPROVED_AMOUNT)
                .description("Montos aprobados")
                .baseUnit(CURRENCY)
                .tag("decided_by", byCommittee ? "committee" : "analyst")
                .register(registry);
    }

    private DistributionSummary disbursedAmount() {
        return DistributionSummary.builder(DISBURSED_AMOUNT)
                .description("Montos desembolsados")
                .baseUnit(CURRENCY)
                .register(registry);
    }
}
