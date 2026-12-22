package com.co.bank.credit.loan_origination_system.loanapplication.infrastructure.out.riskbureau;

import com.co.bank.credit.loan_origination_system.loanapplication.application.port.out.RiskBureauPort;
import com.co.bank.credit.loan_origination_system.loanapplication.domain.CreditScore;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentNumber;
import com.co.bank.credit.loan_origination_system.shared.domain.model.DocumentType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contract test del puerto de la central de riesgo: la misma suite se ejecuta contra el adaptador simulado
 * en proceso y contra el adaptador REST con la central de WireMock. Si los dos la pasan, el caso de uso
 * recibe el mismo score con cualquiera de ellos (Plug &amp; Play).
 */
abstract class RiskBureauPortContractTest {

    /** Implementación bajo prueba. */
    protected abstract RiskBureauPort adapter();

    private CreditScore scoreOf(String document) {
        return adapter().consultScore(DocumentNumber.of(DocumentType.CC, document));
    }

    @Test
    void scoreIsTheLastThreeDigitsOfTheDocument() {
        assertThat(scoreOf("1020304750").getValue()).isEqualTo(750);
    }

    @Test
    void lowScoreForDocumentsEndingInALowNumber() {
        assertThat(scoreOf("1020304450").getValue()).isEqualTo(450);
    }

    @Test
    void leadingZerosAreIgnored() {
        assertThat(scoreOf("1020304050").getValue()).isEqualTo(50);
    }

    @Test
    void scoreCanBeZero() {
        assertThat(scoreOf("1020304000").getValue()).isZero();
    }

    @Test
    void separatorsInTheDocumentAreNormalizedBeforeTheQuery() {
        assertThat(scoreOf("1.020.304.820").getValue()).isEqualTo(820);
    }
}
