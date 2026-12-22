package com.co.bank.credit.loan_origination_system.notification.application.port.out;

/**
 * Canal por el que se avisa al cliente (correo, SMS...). Hoy lo implementa un adaptador que
 * escribe en el log.
 */
@FunctionalInterface
public interface NotificationSenderPort {

    void send(String applicationNumber, String message);
}
