package com.co.bank.credit.loan_origination_system.survey.infrastructure.out.persistence.jpa;

import com.co.bank.credit.loan_origination_system.loanapplication.domain.LoanApplicationId;
import com.co.bank.credit.loan_origination_system.survey.application.port.out.SurveyCommandPort;
import com.co.bank.credit.loan_origination_system.survey.domain.Survey;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador de persistencia de encuestas con JPA: PostgreSQL o MySQL (perfiles {@code postgres} y {@code mysql}).
 */
@Component
@Profile({"postgres", "mysql"})
@Transactional
public class SurveyJpaAdapter implements SurveyCommandPort {

    private final SurveyJpaRepository repository;

    public SurveyJpaAdapter(SurveyJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByLoanApplication(LoanApplicationId loanApplicationId) {
        return repository.existsByLoanApplicationId(loanApplicationId.getValue());
    }

    @Override
    public void save(Survey survey) {
        SurveyJpaEntity entity = new SurveyJpaEntity();
        entity.id = survey.getId().getValue();
        entity.loanApplicationId = survey.getLoanApplicationId().getValue();
        entity.customerId = survey.getCustomerId().getValue();
        entity.closingStatus = survey.getClosingStatus().name();
        entity.rating = survey.getRating().getValue();
        entity.comment = survey.getComment().orElse(null);
        entity.answeredAt = survey.getAnsweredAt();
        repository.save(entity);
    }
}
