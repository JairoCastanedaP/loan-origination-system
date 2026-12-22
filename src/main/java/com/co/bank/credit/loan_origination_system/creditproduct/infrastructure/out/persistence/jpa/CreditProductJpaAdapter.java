package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.in.model.CreditProductView;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductCommandPort;
import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductQueryPort;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProduct;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Adaptador de persistencia de productos con JPA: PostgreSQL o MySQL (perfiles {@code postgres} y {@code mysql}).
 */
@Component
@Profile({"postgres", "mysql"})
@Transactional
public class CreditProductJpaAdapter implements CreditProductCommandPort, CreditProductQueryPort {

    private final CreditProductJpaRepository repository;

    public CreditProductJpaAdapter(CreditProductJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CreditProduct> findById(CreditProductId id) {
        return repository.findById(id.getValue()).map(CreditProductJpaMapper::toDomain);
    }

    @Override
    public void save(CreditProduct product) {
        repository.save(CreditProductJpaMapper.toEntity(product));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CreditProductView> findViewById(CreditProductId id) {
        return findById(id).map(CreditProductView::from);
    }
}
