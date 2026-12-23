package com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging;

import com.co.bank.credit.loan_origination_system.shared.application.port.out.MessageBrokerPort;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.messaging.kafka.KafkaMessageBrokerAdapter;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.TraceContextPropagation;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adaptador de Kafka contra un broker real (Testcontainers, requiere Docker). Usa la imagen 3.8: con la 3.9,
 * el arranque de Testcontainers 2.0 choca con una validación nueva de Kafka sobre advertised.listeners.
 * El protocolo del cliente es el mismo que con el broker 3.9 de docker-compose.
 */
@Testcontainers
class KafkaMessageBrokerAdapterContractTest extends MessageBrokerPortContractTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer("apache/kafka:3.8.1");

    private static KafkaConsumer<String, String> consumer;
    private static Iterator<ConsumerRecord<String, String>> pending = List.<ConsumerRecord<String, String>>of().iterator();

    private static TraceContextPropagation noTracing() {
        StaticListableBeanFactory beans = new StaticListableBeanFactory();
        return new TraceContextPropagation(beans.getBeanProvider(io.micrometer.tracing.Tracer.class),
                beans.getBeanProvider(io.micrometer.tracing.propagation.Propagator.class));
    }

    private static KafkaTemplate<String, String> template(String bootstrapServers) {
        return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.MAX_BLOCK_MS_CONFIG, 2000)));
    }

    @BeforeAll
    static void subscribe() {
        consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "contract-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class));
        consumer.subscribe(List.of(DESTINATION));
    }

    @AfterAll
    static void close() {
        consumer.close();
    }

    @Override
    protected MessageBrokerPort broker() {
        return new KafkaMessageBrokerAdapter(template(kafka.getBootstrapServers()), noTracing());
    }

    @Override
    protected MessageBrokerPort unreachableBroker() {
        return new KafkaMessageBrokerAdapter(template("localhost:1"), noTracing());
    }

    @Override
    protected ReceivedMessage receive() {
        long deadline = System.currentTimeMillis() + 15_000;
        while (!pending.hasNext() && System.currentTimeMillis() < deadline) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
            pending = records.iterator();
        }
        ConsumerRecord<String, String> record = pending.next();
        return new ReceivedMessage(record.value(), header(record, "eventId"), header(record, "eventType"));
    }

    private static String header(ConsumerRecord<String, String> record, String name) {
        return new String(record.headers().lastHeader(name).value(), StandardCharsets.UTF_8);
    }
}
