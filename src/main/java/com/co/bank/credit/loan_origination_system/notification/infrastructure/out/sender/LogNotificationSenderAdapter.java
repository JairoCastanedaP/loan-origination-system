package com.co.bank.credit.loan_origination_system.notification.infrastructure.out.sender;

import com.co.bank.credit.loan_origination_system.notification.application.port.out.NotificationSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Envío simulado: escribe la notificación en el log. Un envío real (correo, SMS) sería otro adaptador
 * de este mismo puerto.
 */
@Component
public class LogNotificationSenderAdapter implements NotificationSenderPort {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationSenderAdapter.class);

    @Override
    public void send(String applicationNumber, String message) {
        log.info("Notificación al cliente [{}]: {}", applicationNumber, message);
    }
}
