package com.co.bank.credit.loan_origination_system.shared.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Reloj que reciben los servicios de aplicación. La zona horaria define la fecha local del negocio.
 */
@Configuration
public class ClockConfig {

    @Bean
    Clock clock(@Value("${app.time-zone:America/Bogota}") String timeZone) {
        return Clock.system(ZoneId.of(timeZone));
    }
}
