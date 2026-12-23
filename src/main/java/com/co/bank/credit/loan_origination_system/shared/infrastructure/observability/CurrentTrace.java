package com.co.bank.credit.loan_origination_system.shared.infrastructure.observability;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Da el traceId de la petición en curso: el identificador que une la traza, los logs y las métricas de
 * una misma operación. Si el tracing está apagado (por ejemplo, en pruebas), no hay traceId.
 */
@Component
public class CurrentTrace {

    private final ObjectProvider<Tracer> tracer;

    public CurrentTrace(ObjectProvider<Tracer> tracer) {
        this.tracer = tracer;
    }

    public Optional<String> traceId() {
        return Optional.ofNullable(tracer.getIfAvailable())
                .map(Tracer::currentSpan)
                .map(Span::context)
                .map(context -> context.traceId())
                .filter(id -> !id.isBlank() && !id.chars().allMatch(c -> c == '0'));
    }
}
