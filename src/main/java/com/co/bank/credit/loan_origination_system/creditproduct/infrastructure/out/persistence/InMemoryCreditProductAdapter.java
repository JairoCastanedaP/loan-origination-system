package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.out.persistence;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.model.CreditProductView;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductCommandPort;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductQueryPort;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProduct;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador en memoria (perfil {@code memory}), para ejecutar sin base de datos. En el perfil
 * {@code postgres} o {@code mysql} se usa el adaptador JPA.
 */
@Component
@Profile("memory")
public class InMemoryCreditProductAdapter implements CreditProductCommandPort, CreditProductQueryPort {

    private final Map<CreditProductId, CreditProduct> products = new ConcurrentHashMap<>();

    @Override
    public Optional<CreditProduct> findById(CreditProductId id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public void save(CreditProduct product) {
        products.put(product.getId(), product);
    }

    @Override
    public Optional<CreditProductView> findViewById(CreditProductId id) {
        return findById(id).map(CreditProductView::from);
    }
}
