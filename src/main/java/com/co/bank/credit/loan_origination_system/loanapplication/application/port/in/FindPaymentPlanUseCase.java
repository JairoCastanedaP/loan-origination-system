package com.co.bank.credit.loan_origination_system.loanapplication.application.port.in;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.model.PaymentPlanView;
import com.co.bank.credit.loan_origination_system.loanapplication.application.port.in.query.FindPaymentPlanQuery;

/**
 * RF-16: consultar el plan de pagos de una solicitud aprobada.
 */
@FunctionalInterface
public interface FindPaymentPlanUseCase {

    PaymentPlanView findPaymentPlan(FindPaymentPlanQuery query);
}
