package com.co.bank.credit.loan_origination_system.shared.infrastructure.observability;

import io.micrometer.common.KeyValue;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.function.Supplier;

/**
 * Decorador que observa cada llamada a un caso de uso, con el mismo mecanismo que
 * {@code TransactionalUseCaseDecorator}: un proxy que implementa las interfaces {@code XxxUseCase}.
 * <p>
 * Una sola {@link Observation} de Micrometer produce dos señales:
 * <ul>
 *   <li><b>Traza:</b> un span "SubmitLoanApplicationService.submit" dentro de la petición HTTP, con las
 *       consultas SQL, la llamada a la central de riesgo y el envío a Kafka como hijos.</li>
 *   <li><b>Métrica:</b> el timer {@code loan.use-case} (en Prometheus, {@code loan_use_case_milliseconds}),
 *       con las etiquetas {@code use_case}, {@code method} y {@code error}. De ahí salen las métricas RED de
 *       cada caso de uso: cuántas llamadas (Rate), cuántas con error (Errors) y cuánto tardan (Duration).</li>
 * </ul>
 * Los servicios de aplicación no se enteran: la observación se agrega desde la infraestructura.
 */
public final class ObservedUseCaseDecorator implements InvocationHandler {

    /** Nombre de la observación: es el nombre de la métrica y el prefijo del span. */
    public static final String OBSERVATION_NAME = "loan.use-case";

    /** Etiqueta con el nombre del caso de uso. */
    public static final String USE_CASE_TAG = "use_case";

    private final Object target;
    private final String useCaseName;
    private final Supplier<ObservationRegistry> registry;

    private ObservedUseCaseDecorator(Object target, String useCaseName, Supplier<ObservationRegistry> registry) {
        this.target = target;
        this.useCaseName = useCaseName;
        this.registry = registry;
    }

    /**
     * Envuelve {@code target} en un proxy que implementa {@code useCaseInterfaces}.
     *
     * @param useCaseName nombre con el que aparece el caso de uso en trazas y métricas
     */
    public static Object decorate(Object target, Class<?>[] useCaseInterfaces, String useCaseName,
                                  Supplier<ObservationRegistry> registry) {
        return Proxy.newProxyInstance(useCaseInterfaces[0].getClassLoader(), useCaseInterfaces,
                new ObservedUseCaseDecorator(target, useCaseName, registry));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return invokeTarget(method, args);
        }
        // Etiquetas de baja cardinalidad (pocos valores posibles): sirven para agrupar métricas.
        // Nunca se etiqueta con ids o documentos: cada valor distinto crearía una serie nueva en Prometheus.
        // El contexto se arma antes de crear la observación: así los filtros (ObservationPredicate) ya ven el
        // caso de uso al decidir si la registran
        Observation observation = Observation.createNotStarted(OBSERVATION_NAME, () -> {
            Observation.Context context = new Observation.Context();
            context.setContextualName(useCaseName + "." + method.getName());
            context.addLowCardinalityKeyValue(KeyValue.of(USE_CASE_TAG, useCaseName));
            context.addLowCardinalityKeyValue(KeyValue.of("method", method.getName()));
            return context;
        }, registry.get());
        // observe() abre el span, lo deja como actual mientras corre el caso de uso (así los logs llevan su
        // traceId), registra la excepción si la hay y lo cierra al final
        return observation.observeChecked(() -> {
            try {
                return invokeTarget(method, args);
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Throwable e) {
                throw new UndeclaredThrowableException(e);
            }
        });
    }

    private Object invokeTarget(Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
