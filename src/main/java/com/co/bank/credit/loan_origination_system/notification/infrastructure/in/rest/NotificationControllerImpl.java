package com.co.bank.credit.loan_origination_system.notification.infrastructure.in.rest;

import com.co.bank.credit.loan_origination_system.notification.application.port.in.FindNotificationsUseCase;
import com.co.bank.credit.loan_origination_system.notification.application.port.in.query.FindNotificationsQuery;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.ApiPaths;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.common.Response;
import com.co.bank.credit.loan_origination_system.shared.infrastructure.web.controller.GenericController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.LOAN_APPLICATIONS)
public class NotificationControllerImpl extends GenericController implements NotificationController {

    private final FindNotificationsUseCase findNotificationsUseCase;

    public NotificationControllerImpl(FindNotificationsUseCase findNotificationsUseCase) {
        this.findNotificationsUseCase = findNotificationsUseCase;
    }

    @Override
    public ResponseEntity<Response<List<NotificationResponse>>> findByLoanApplication(UUID id) {
        return ok(findNotificationsUseCase.findByLoanApplication(new FindNotificationsQuery(id)).stream()
                .map(n -> new NotificationResponse(n.eventId(), n.eventType(), n.message(), n.occurredOn(),
                        n.sentAt()))
                .toList());
    }
}
