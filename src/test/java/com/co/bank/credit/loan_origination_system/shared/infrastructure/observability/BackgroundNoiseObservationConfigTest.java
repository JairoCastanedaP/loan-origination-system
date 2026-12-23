package com.co.bank.credit.loan_origination_system.shared.infrastructure.observability;

import com.co.bank.credit.loan_origination_system.customer.application.port.in.FindCustomerByIdUseCase;
import io.micrometer.observation.Observation;
import io.micrometer.observation.tck.TestObservationRegistry;
import org.junit.jupiter.api.Test;

import static io.micrometer.observation.tck.TestObservationRegistryAssert.assertThat;

class BackgroundNoiseObservationConfigTest {

    private final TestObservationRegistry registry = TestObservationRegistry.create();

    {
        registry.observationConfig().observationPredicate(new BackgroundNoiseObservationConfig().ignoreBackgroundNoise());
        // Como management.observations.enable.tasks.scheduled=false
        registry.observationConfig().observationPredicate((name, context) -> !name.startsWith("tasks.scheduled"));
    }

    private void callUseCase(String useCaseName) {
        FindCustomerByIdUseCase useCase = (FindCustomerByIdUseCase) ObservedUseCaseDecorator.decorate(
                (FindCustomerByIdUseCase) query -> null, new Class<?>[]{FindCustomerByIdUseCase.class}, useCaseName,
                () -> registry);
        useCase.findById(null);
    }

    @Test
    void thePeriodicRelayPassIsNotObservedButBusinessUseCasesAre() {
        callUseCase("RelayOutboxMessagesService");
        assertThat(registry).doesNotHaveAnyObservation();

        callUseCase("ApproveLoanApplicationService");
        assertThat(registry).hasSingleObservationThat()
                .hasLowCardinalityKeyValue(ObservedUseCaseDecorator.USE_CASE_TAG, "ApproveLoanApplicationService");
    }

    @Test
    void insideADisabledScheduledTaskTheRelayAndItsSqlAreStillIgnored() {
        Observation.createNotStarted("tasks.scheduled.execution", registry).observe(() -> {
            callUseCase("RelayOutboxMessagesService");
            Observation.createNotStarted("jdbc.query", registry).observe(() -> { });
        });

        assertThat(registry).doesNotHaveAnyObservation();
    }

    @Test
    void sqlIsObservedOnlyInsideARequestOrUseCase() {
        Observation.createNotStarted("jdbc.query", registry).observe(() -> { });
        assertThat(registry).doesNotHaveAnyObservation();

        Observation.createNotStarted("http.server.requests", registry)
                .observe(() -> Observation.createNotStarted("jdbc.query", registry).observe(() -> { }));
        assertThat(registry).hasNumberOfObservationsEqualTo(2)
                .hasObservationWithNameEqualTo("jdbc.query");
    }
}
