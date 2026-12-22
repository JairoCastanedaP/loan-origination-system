package com.co.bank.credit.loan_origination_system.customer.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.customer.domain.Customer;
import com.co.bank.credit.loan_origination_system.customer.domain.CustomerId;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Email;
import com.co.bank.credit.loan_origination_system.shared.domain.model.FirstName;
import com.co.bank.credit.loan_origination_system.shared.domain.model.LastName;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;
import com.co.bank.credit.loan_origination_system.shared.domain.model.PhoneNumber;

import java.util.Currency;

final class CustomerJpaMapper {

    private CustomerJpaMapper() {
    }

    static CustomerJpaEntity toEntity(Customer customer) {
        CustomerJpaEntity entity = new CustomerJpaEntity();
        entity.id = customer.getId().getValue();
        entity.documentType = customer.getDocument().getType().name();
        entity.documentNumber = customer.getDocument().getNumber();
        entity.firstName = customer.getFirstName().getValue();
        entity.lastName = customer.getLastName().getValue();
        entity.email = customer.getEmail().getValue();
        entity.phone = customer.getPhone().getValue();
        entity.monthlyIncome = customer.getMonthlyIncome().getAmount();
        entity.currency = customer.getMonthlyIncome().getCurrency().getCurrencyCode();
        return entity;
    }

    static Customer toDomain(CustomerJpaEntity entity) {
        return Customer.reconstitute(
                CustomerId.of(entity.id),
                DocumentNumber.of(entity.documentType, entity.documentNumber),
                FirstName.of(entity.firstName),
                LastName.of(entity.lastName),
                Email.of(entity.email),
                PhoneNumber.of(entity.phone),
                Money.of(entity.monthlyIncome, Currency.getInstance(entity.currency)));
    }
}
