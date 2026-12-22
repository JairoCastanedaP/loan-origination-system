package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditScore;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
/**
 * Central de riesgo simulada y determinista, para probar el flujo sin un servicio externo:
 * el score son los tres últimos dígitos del documento (CC 1020304750 → 750).
 * Si el documento no termina en tres dígitos, el score sale de su hash.
 * Es la implementación por defecto ({@code app.risk-bureau.mode=simulated}); la alternativa es
 * {@link RestRiskBureauAdapter}. El bean se declara en {@code RiskBureauConfig}.
 */
public class SimulatedRiskBureauAdapter implements RiskBureauPort {

    @Override
    public CreditScore consultScore(DocumentNumber document) {
        String number = document.getNumber();
        String lastThree = number.length() >= 3 ? number.substring(number.length() - 3) : number;
        if (lastThree.chars().allMatch(Character::isDigit)) {
            return CreditScore.of(Integer.parseInt(lastThree));
        }
        return CreditScore.of(Math.floorMod(number.hashCode(), CreditScore.MAX + 1));
    }
}
