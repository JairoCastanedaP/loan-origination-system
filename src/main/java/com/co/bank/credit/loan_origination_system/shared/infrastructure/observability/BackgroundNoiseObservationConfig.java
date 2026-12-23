package com.co.bank.credit.loan_origination_system.shared.infrastructure.observability;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationPredicate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

/**
 * Filtro de observaciones: qué se mide y se traza y qué no.
 * <p>
 * El relay del outbox revisa la tabla cada 500 ms y la métrica {@code loan.outbox.pending} la cuenta en cada
 * exportación. Sin este filtro, cada una de esas consultas sería una traza suelta en Tempo (cientos por
 * minuto) y taparía las trazas útiles. Se descartan:
 * <ul>
 *   <li>las pasadas periódicas del outbox (relay y purga), cuando no hay una petición alrededor;</li>
 *   <li>las consultas SQL ({@code jdbc.*}) que no pertenecen a ninguna petición ni caso de uso.</li>
 * </ul>
 * Lo que sí importa se conserva: cada mensaje que el relay publica abre su span dentro de la traza de la
 * petición que lo originó, y el SQL dentro de una petición se sigue registrando.
 */
@Configuration(proxyBeanMethods = false)
public class BackgroundNoiseObservationConfig {

    private static final Set<String> BACKGROUND_USE_CASES = Set.of(
            "RelayOutboxMessagesService", "PurgeOutboxMessagesService");

    @Bean
    ObservationPredicate ignoreBackgroundNoise() {
        return (name, context) -> {
            // Un padre "noop" no cuenta: la tarea programada desactivada sigue abriendo un scope vacío
            var parent = context.getParentObservation();
            if (parent != null && !(parent instanceof Observation observation && observation.isNoop())) {
                return true;
            }
            if (name.startsWith("jdbc.")) {
                return false;
            }
            if (ObservedUseCaseDecorator.OBSERVATION_NAME.equals(name)) {
                var useCase = context.getLowCardinalityKeyValue(ObservedUseCaseDecorator.USE_CASE_TAG);
                return useCase == null || !BACKGROUND_USE_CASES.contains(useCase.getValue());
            }
            return true;
        };
    }
}
