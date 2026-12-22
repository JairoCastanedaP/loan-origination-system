package com.co.bank.credit.loan_origination_system.shared.infrastructure.transaction;

import com.co.bank.credit.loan_origination_system.customer.application.port.in.FindCustomerByIdUseCase;
import com.co.bank.credit.loan_origination_system.customer.application.exception.CustomerNotFoundException;
import com.co.bank.credit.loan_origination_system.customer.application.port.in.query.FindCustomerByIdQuery;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionalUseCaseDecoratorTest {

    private final AtomicInteger transactions = new AtomicInteger();
    private final TransactionOperations counting = new TransactionOperations() {
        @Override
        public <T> T execute(TransactionCallback<T> action) {
            transactions.incrementAndGet();
            return action.doInTransaction(null);
        }
    };

    @Test
    void runsEveryCallInsideATransactionAndPropagatesExceptions() {
        FindCustomerByIdUseCase target = query -> {
            throw new CustomerNotFoundException(query.customerId());
        };
        FindCustomerByIdUseCase decorated = (FindCustomerByIdUseCase) TransactionalUseCaseDecorator.decorate(
                target, new Class<?>[]{FindCustomerByIdUseCase.class}, () -> counting);

        assertThatThrownBy(() -> decorated.findById(new FindCustomerByIdQuery(UUID.randomUUID())))
                .isInstanceOf(CustomerNotFoundException.class);
        assertThat(transactions).hasValue(1);
    }
}
