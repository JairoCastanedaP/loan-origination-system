package com.co.bank.credit.loan_origination_system.shared.infrastructure.observability;

import com.co.bank.credit.loan_origination_system.customer.application.exception.CustomerNotFoundException;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.FindCustomerByIdUseCase;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.query.FindCustomerByIdQuery;
import io.micrometer.observation.tck.TestObservationRegistry;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.micrometer.observation.tck.TestObservationRegistryAssert.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ObservedUseCaseDecoratorTest {

    private final TestObservationRegistry registry = TestObservationRegistry.create();

    private FindCustomerByIdUseCase decorate(FindCustomerByIdUseCase target) {
        return (FindCustomerByIdUseCase) ObservedUseCaseDecorator.decorate(target,
                new Class<?>[]{FindCustomerByIdUseCase.class}, "FindCustomerByIdService", () -> registry);
    }

    @Test
    void eachCallIsAnObservationNamedAfterTheUseCaseAndMethod() {
        FindCustomerByIdUseCase decorated = decorate(query -> null);

        decorated.findById(new FindCustomerByIdQuery(UUID.randomUUID()));

        assertThat(registry).hasSingleObservationThat()
                .hasNameEqualTo(ObservedUseCaseDecorator.OBSERVATION_NAME)
                .hasContextualNameEqualTo("FindCustomerByIdService.findById")
                .hasLowCardinalityKeyValue("use_case", "FindCustomerByIdService")
                .hasLowCardinalityKeyValue("method", "findById")
                .hasBeenStarted()
                .hasBeenStopped()
                .doesNotHaveError();
    }

    @Test
    void anExceptionIsRecordedInTheObservationAndPropagatedUnchanged() {
        FindCustomerByIdUseCase decorated = decorate(query -> {
            throw new CustomerNotFoundException(query.customerId());
        });

        assertThatThrownBy(() -> decorated.findById(new FindCustomerByIdQuery(UUID.randomUUID())))
                .isInstanceOf(CustomerNotFoundException.class);
        assertThat(registry).hasSingleObservationThat()
                .hasBeenStopped()
                .assertThatError().isInstanceOf(CustomerNotFoundException.class);
    }
}
