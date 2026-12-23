package com.co.bank.credit.loan_origination_system.shared.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Tópicos de Kafka (solo con {@code app.messaging.broker=kafka}) y manejo de errores del consumidor: 2 reintentos con 1 segundo de espera y, si sigue
 * fallando, el mensaje va al tópico {@code <tópico>.DLT} (dead letter) para revisarlo sin bloquear
 * la cola.
 */
@Configuration
@ConditionalOnProperty(name = "app.messaging.broker", havingValue = "kafka", matchIfMissing = true)
public class KafkaConfig {

    @Bean
    NewTopic loanApplicationEventsTopic(@Value("${app.messaging.destinations.loan-application-events}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic loanApplicationEventsDeadLetterTopic(@Value("${app.messaging.destinations.loan-application-events}") String name) {
        return TopicBuilder.name(name + ".DLT").partitions(1).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        return new DefaultErrorHandler(new DeadLetterPublishingRecoverer(kafkaTemplate), new FixedBackOff(1000L, 2));
    }
}
