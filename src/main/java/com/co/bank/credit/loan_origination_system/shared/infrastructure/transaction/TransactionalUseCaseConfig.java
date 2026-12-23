package com.co.bank.credit.loan_origination_system.shared.infrastructure.transaction;

import com.co.bank.credit.loan_origination_system.shared.infrastructure.observability.ObservedUseCaseDecorator;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Arrays;

/**
 * Aplica {@link TransactionalUseCaseDecorator} a todos los servicios de aplicación, de forma
 * transversal (como un aspecto): cualquier bean de un paquete {@code ..application.service..} se
 * envuelve a través de sus interfaces {@code XxxUseCase}.
 * <p>
 * Con los perfiles {@code postgres} y {@code mysql} usa el gestor de transacciones de JPA; con {@code memory}, donde no
 * hay base de datos, ejecuta sin transacción.
 */
@Configuration
public class TransactionalUseCaseConfig {

    @Bean
    TransactionOperations useCaseTransactions(ObjectProvider<PlatformTransactionManager> transactionManager) {
        PlatformTransactionManager manager = transactionManager.getIfAvailable();
        return manager == null ? TransactionOperations.withoutTransaction() : new TransactionTemplate(manager);
    }

    /**
     * Envuelve cada servicio en dos decoradores, de afuera hacia adentro:
     * <pre>
     *   ObservedUseCaseDecorator → TransactionalUseCaseDecorator → servicio
     * </pre>
     * La observación queda por fuera para que su duración incluya el commit de la transacción.
     */
    @Bean
    static BeanPostProcessor transactionalUseCasePostProcessor(ObjectProvider<TransactionOperations> transactions,
                                                               ObjectProvider<ObservationRegistry> observations) {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) {
                if (!bean.getClass().getPackageName().contains(".application.service")) {
                    return bean;
                }
                Class<?>[] useCases = Arrays.stream(bean.getClass().getInterfaces())
                        .filter(i -> i.getSimpleName().endsWith("UseCase"))
                        .toArray(Class<?>[]::new);
                if (useCases.length == 0) {
                    return bean;
                }
                Object transactional = TransactionalUseCaseDecorator.decorate(bean, useCases, transactions::getObject);
                return ObservedUseCaseDecorator.decorate(transactional, useCases, bean.getClass().getSimpleName(),
                        () -> observations.getIfAvailable(() -> ObservationRegistry.NOOP));
            }
        };
    }
}
