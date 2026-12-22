package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;

/** El contrato de la central de riesgo contra el adaptador simulado en proceso. */
class SimulatedRiskBureauAdapterContractTest extends RiskBureauPortContractTest {

    private final RiskBureauPort adapter = new SimulatedRiskBureauAdapter();

    @Override
    protected RiskBureauPort adapter() {
        return adapter;
    }
}
