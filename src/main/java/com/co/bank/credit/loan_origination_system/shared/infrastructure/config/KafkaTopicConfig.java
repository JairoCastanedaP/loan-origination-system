package com.co.bank.credit.loan_origination_system.shared.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Crea el tópico de eventos de la solicitud al arrancar, si no existe.
 */
@Configuration
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class KafkaTopicConfig {

    @Bean
    NewTopic loanApplicationEventsTopic(@Value("${app.kafka.topics.loan-application-events}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }
}
