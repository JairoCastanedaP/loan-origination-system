package com.co.bank.credit.loan_origination_system.shared.infrastructure.outbox;

import com.co.bank.credit.loan_origination_system.shared.application.port.in.PurgeOutboxMessagesUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.RelayOutboxMessagesUseCase;
import com.co.bank.credit.loan_origination_system.shared.application.port.in.model.RelayResult;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.application.port.out.OutboxPort;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Relay del outbox: cada {@code app.outbox.relay.interval} publica los mensajes pendientes en el broker.
 * Si el broker no está disponible, los mensajes esperan en la tabla y salen solos cuando vuelve.
 * <p>
 * Métricas para Grafana:
 * <ul>
 *   <li>{@code loan.outbox.pending}: mensajes esperando. Si crece sin parar, el broker está caído.</li>
 *   <li>{@code loan.outbox.published} y {@code loan.outbox.failed}: publicaciones, por broker.</li>
 *   <li>{@code loan.outbox.lag}: desde que ocurrió el evento hasta que llegó al broker.</li>
 * </ul>
 */
@Component
@ConditionalOnExpression("'${app.messaging.broker:kafka}' != 'none'")
public class OutboxRelayScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);

    private final RelayOutboxMessagesUseCase relayUseCase;
    private final PurgeOutboxMessagesUseCase purgeUseCase;
    private final int batchSize;
    private final Duration retention;
    private final Counter published;
    private final Counter failed;
    private final Timer lag;
    private volatile boolean brokerWasDown;

    public OutboxRelayScheduler(RelayOutboxMessagesUseCase relayUseCase, PurgeOutboxMessagesUseCase purgeUseCase,
                                OutboxPort outboxPort, MessageBrokerPort broker, MeterRegistry registry,
                                @Value("${app.outbox.relay.batch-size:50}") int batchSize,
                                @Value("${app.outbox.retention:7d}") Duration retention) {
        this.relayUseCase = relayUseCase;
        this.purgeUseCase = purgeUseCase;
        this.batchSize = batchSize;
        this.retention = retention;
        Gauge.builder("loan.outbox.pending", outboxPort, OutboxPort::countPending)
                .description("Mensajes del outbox pendientes de publicar").register(registry);
        this.published = Counter.builder("loan.outbox.published").tag("broker", broker.name())
                .description("Mensajes del outbox publicados en el broker").register(registry);
        this.failed = Counter.builder("loan.outbox.failed").tag("broker", broker.name())
                .description("Intentos de publicación que el broker no confirmó").register(registry);
        this.lag = Timer.builder("loan.outbox.lag").tag("broker", broker.name())
                .description("Tiempo desde que ocurre el evento hasta que llega al broker")
                .publishPercentileHistogram().register(registry);
    }

    @Scheduled(fixedDelayString = "${app.outbox.relay.interval:500ms}")
    public void relay() {
        RelayResult result;
        do {
            result = relayUseCase.relay(batchSize);
            published.increment(result.published());
            failed.increment(result.failed());
            result.lags().forEach(lag::record);
        } while (result.failed() == 0 && result.published() == batchSize);   // aún puede haber más

        if (result.failed() > 0 && !brokerWasDown) {
            log.warn("Outbox: the broker did not confirm a message; pending messages will be retried");
        } else if (result.failed() == 0 && brokerWasDown) {
            log.info("Outbox: the broker is reachable again; pending messages are being published");
        }
        brokerWasDown = result.failed() > 0;
    }

    @Scheduled(cron = "${app.outbox.purge-cron:0 30 3 * * *}")
    public void purge() {
        int deleted = purgeUseCase.purge(retention);
        log.info("Outbox: {} published messages older than {} deleted", deleted, retention);
    }
}
