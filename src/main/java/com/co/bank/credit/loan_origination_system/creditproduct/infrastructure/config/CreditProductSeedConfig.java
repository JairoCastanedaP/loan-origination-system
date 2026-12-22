package com.co.bank.credit.loan_origination_system.creditproduct.infrastructure.config;

import com.co.bank.credit.loan_origination_system.creditproduct.application.port.out.CreditProductCommandPort;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProduct;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductId;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.CreditProductType;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.InterestRate;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.RequirementType;
import com.co.bank.credit.loan_origination_system.creditproduct.domain.Term;
import com.co.bank.credit.loan_origination_system.shared.domain.model.Money;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.EnumSet;
import java.util.List;

/**
 * Carga los dos productos acordados (Libre inversión y Vehículo) con ids fijos, si todavía no existen,
 * para poder probar la API de inmediato. Se desactiva con {@code app.seed.enabled=false}.
 */
@Configuration
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class CreditProductSeedConfig {

    public static final String PERSONAL_LOAN_ID = "11111111-1111-4111-8111-111111111111";
    public static final String VEHICLE_LOAN_ID = "22222222-2222-4222-8222-222222222222";

    private static final Logger log = LoggerFactory.getLogger(CreditProductSeedConfig.class);

    @Bean
    ApplicationRunner creditProductSeed(CreditProductCommandPort creditProductCommandPort) {
        return args -> List.of(
                CreditProduct.create(CreditProductId.of(PERSONAL_LOAN_ID), "Libre inversión",
                        CreditProductType.PERSONAL_LOAN, InterestRate.ofAnnualPercentage("24"),
                        Money.of("1000000"), Money.of("100000000"), Term.ofMonths(12), Term.ofMonths(60),
                        Money.of("80000"),
                        EnumSet.of(RequirementType.IDENTITY_DOCUMENT, RequirementType.EMPLOYMENT_CERTIFICATE)),
                CreditProduct.create(CreditProductId.of(VEHICLE_LOAN_ID), "Vehículo",
                        CreditProductType.VEHICLE_LOAN, InterestRate.ofAnnualPercentage("19.5"),
                        Money.of("5000000"), Money.of("150000000"), Term.ofMonths(12), Term.ofMonths(72),
                        Money.of("120000"),
                        EnumSet.of(RequirementType.IDENTITY_DOCUMENT, RequirementType.EMPLOYMENT_CERTIFICATE,
                                RequirementType.VEHICLE_QUOTE)))
                .forEach(product -> {
                    if (creditProductCommandPort.findById(product.getId()).isEmpty()) {
                        creditProductCommandPort.save(product);
                        log.info("Producto de ejemplo creado: {} ({})", product.getName(), product.getId());
                    }
                });
    }
}
