package com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.customer.application.port.in.model.CustomerView;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerCommandPort;
import com.co.bank.credit.loan_origination_system.customer.application.port.out.CustomerQueryPort;
import com.co.bank.credit.loan_origination_system.customer.domain.Customer;
import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentType;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Email;
import com.co.bank.credit.loan_origination_system.shared.domain.model.FirstName;
import com.co.bank.credit.loan_origination_system.shared.domain.model.LastName;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;
import com.co.bank.credit.loan_origination_system.shared.domain.model.PhoneNumber;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contract test de los puertos de salida de clientes: la misma suite se ejecuta contra cada
 * implementación (en memoria y JPA con PostgreSQL). Si una implementación nueva hereda esta clase y
 * pasa, se puede intercambiar sin tocar el dominio ni los casos de uso (Plug &amp; Play).
 */
public abstract class CustomerPersistenceContractTest {

    private static final AtomicLong DOCUMENTS = new AtomicLong(5_000_000_000L);

    /** Implementación bajo prueba: debe cumplir los dos puertos. */
    protected abstract <T extends CustomerCommandPort & CustomerQueryPort> T adapter();

    private static Customer newCustomer() {
        return Customer.create(CustomerId.generate(),
                DocumentNumber.of(DocumentType.CC, String.valueOf(DOCUMENTS.incrementAndGet())),
                FirstName.of("Laura"), LastName.of("Gómez"), Email.of("laura@example.com"),
                PhoneNumber.of("3001234567"), Money.of("4500000.50"));
    }

    @Test
    void savedCustomerCanBeLoadedWithTheSameData() {
        Customer customer = newCustomer();

        adapter().save(customer);

        assertThat(adapter().findById(customer.getId())).get().satisfies(found -> {
            assertThat(found).isEqualTo(customer);
            assertThat(found.getDocument()).isEqualTo(customer.getDocument());
            assertThat(found.getMonthlyIncome()).isEqualTo(Money.of("4500000.50"));
            assertThat(found.fullName()).isEqualTo("Laura Gómez");
        });
    }

    @Test
    void savingAgainUpdatesTheCustomer() {
        Customer customer = newCustomer();
        adapter().save(customer);

        customer.updateMonthlyIncome(Money.of("6000000"));
        adapter().save(customer);

        assertThat(adapter().findById(customer.getId())).get()
                .satisfies(found -> assertThat(found.getMonthlyIncome()).isEqualTo(Money.of("6000000")));
    }

    @Test
    void existsByDocumentOnlyForRegisteredDocuments() {
        Customer customer = newCustomer();
        adapter().save(customer);

        assertThat(adapter().existsByDocument(customer.getDocument())).isTrue();
        assertThat(adapter().existsByDocument(DocumentNumber.of(DocumentType.CC, "1234567"))).isFalse();
    }

    @Test
    void viewsAreFoundByIdAndByDocument() {
        Customer customer = newCustomer();
        adapter().save(customer);

        CustomerView byId = adapter().findViewById(customer.getId()).orElseThrow();
        CustomerView byDocument = adapter().findViewByDocument(customer.getDocument()).orElseThrow();

        assertThat(byId).isEqualTo(byDocument);
        assertThat(byId.documentType()).isEqualTo("CC");
        assertThat(byId.currency()).isEqualTo("COP");
    }

    @Test
    void unknownCustomersAreEmpty() {
        assertThat(adapter().findById(CustomerId.generate())).isEmpty();
        assertThat(adapter().findViewById(CustomerId.generate())).isEmpty();
        assertThat(adapter().findViewByDocument(DocumentNumber.of(DocumentType.CC, "7654321"))).isEmpty();
    }
}
