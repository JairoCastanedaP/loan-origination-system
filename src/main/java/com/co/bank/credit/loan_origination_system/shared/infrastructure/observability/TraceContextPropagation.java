package com.co.bank.credit.loan_origination_system.shared.infrastructure.observability;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Guarda y recupera el contexto de una traza en formato W3C ({@code traceparent}).
 * <p>
 * El outbox publica el mensaje más tarde y en otro hilo, fuera de la petición HTTP. Para que la traza no se
 * corte, al guardar el mensaje se anota el {@code traceparent} de la petición, y al publicarlo se abre un
 * span hijo de ese contexto: en Tempo la petición, el envío al broker y el consumidor siguen en una sola traza.
 */
@Component
public class TraceContextPropagation {

    private static final String TRACE_PARENT = "traceparent";

    private final ObjectProvider<Tracer> tracer;
    private final ObjectProvider<Propagator> propagator;

    public TraceContextPropagation(ObjectProvider<Tracer> tracer, ObjectProvider<Propagator> propagator) {
        this.tracer = tracer;
        this.propagator = propagator;
    }

    /** El {@code traceparent} del span activo, o {@code null} si no hay traza. */
    public String currentTraceParent() {
        Tracer t = tracer.getIfAvailable();
        Propagator p = propagator.getIfAvailable();
        if (t == null || p == null || t.currentSpan() == null) {
            return null;
        }
        Map<String, String> carrier = new HashMap<>();
        p.inject(t.currentSpan().context(), carrier, Map::put);
        return carrier.get(TRACE_PARENT);
    }

    /**
     * Ejecuta {@code action} dentro de un span nuevo, hijo de {@code traceParent}. Sin contexto o sin tracing,
     * solo ejecuta la acción.
     */
    public <T> T inChildSpanOf(String traceParent, String spanName, Supplier<T> action) {
        Tracer t = tracer.getIfAvailable();
        Propagator p = propagator.getIfAvailable();
        if (t == null || p == null || traceParent == null) {
            return action.get();
        }
        Span span = p.extract(Map.of(TRACE_PARENT, traceParent), Map::get).name(spanName).start();
        try (Tracer.SpanInScope scope = t.withSpan(span)) {
            return action.get();
        } catch (RuntimeException e) {
            span.error(e);
            throw e;
        } finally {
            span.end();
        }
    }
}
