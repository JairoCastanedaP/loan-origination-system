package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.StatusChangeView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindStatusHistoryQuery;

import java.util.List;

/**
 * RF-19: consultar el historial de estados de una solicitud.
 */
@FunctionalInterface
public interface FindStatusHistoryUseCase {

    List<StatusChangeView> findHistory(FindStatusHistoryQuery query);
}
