package com.co.bank.credit.loan_origination_system.shared.infrastructure.transaction;

import org.springframework.transaction.support.TransactionOperations;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.function.Supplier;

/**
 * Decorador que ejecuta cada llamada a un caso de uso dentro de una transacción.
 * <p>
 * Los servicios de aplicación no conocen Spring: la transacción se agrega desde la infraestructura,
 * envolviendo el servicio en un proxy que implementa las mismas interfaces {@code XxxUseCase}.
 * Si el caso de uso lanza una excepción, la transacción completa se revierte: el agregado, el
 * seguimiento de estados y el consecutivo quedan como estaban.
 */
public final class TransactionalUseCaseDecorator implements InvocationHandler {

    private final Object target;
    private final Supplier<TransactionOperations> transactions;

    private TransactionalUseCaseDecorator(Object target, Supplier<TransactionOperations> transactions) {
        this.target = target;
        this.transactions = transactions;
    }

    /**
     * Envuelve {@code target} en un proxy que implementa {@code useCaseInterfaces}.
     */
    public static Object decorate(Object target, Class<?>[] useCaseInterfaces,
                                  Supplier<TransactionOperations> transactions) {
        return Proxy.newProxyInstance(target.getClass().getClassLoader(), useCaseInterfaces,
                new TransactionalUseCaseDecorator(target, transactions));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return invokeTarget(method, args);
        }
        // Los casos de uso solo lanzan excepciones no chequeadas; esas revierten la transacción.
        return transactions.get().execute(status -> {
            try {
                return invokeTarget(method, args);
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Throwable e) {
                throw new UndeclaredThrowableException(e);
            }
        });
    }

    private Object invokeTarget(Method method, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
