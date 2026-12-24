# Reporte de pruebas

Generado con `./mvnw clean verify` el 2026-12-24.

**532 pruebas, 0 fallidas.** El proveedor de identidad `auth-server` tiene además sus propias 4 pruebas (`./mvnw -f auth-server/pom.xml verify`).

| Suite | Pruebas | Fallidas |
|---|---|---|
| `LoanOriginationSystemApplicationTests` | 1 | 0 |
| `api.LoanOriginationApiTest` | 11 | 0 |
| `api.ObservabilityApiTest` | 5 | 0 |
| `api.RiskBureauUnavailableApiTest` | 1 | 0 |
| `api.SecurityApiTest` | 34 | 0 |
| `architecture.HexagonalArchitectureTest` | 17 | 0 |
| `creditproduct.application.CreditProductServicesTest` | 5 | 0 |
| `creditproduct.domain.CreditProductIdTest` | 6 | 0 |
| `creditproduct.domain.CreditProductTest` | 15 | 0 |
| `creditproduct.domain.InterestRateTest` | 14 | 0 |
| `creditproduct.domain.TermTest` | 13 | 0 |
| `customer.application.CustomerServicesTest` | 6 | 0 |
| `customer.domain.CustomerTest` | 5 | 0 |
| `customer.infrastructure.out.persistence.InMemoryCustomerAdapterContractTest` | 5 | 0 |
| `customer.infrastructure.out.persistence.jpa.CustomerJpaAdapterContractTest` | 5 | 0 |
| `customer.infrastructure.out.persistence.jpa.CustomerJpaAdapterMySqlContractTest` | 5 | 0 |
| `loanapplication.application.LoanApplicationReviewServicesTest` | 13 | 0 |
| `loanapplication.application.LoanApplicationServicesTest` | 9 | 0 |
| `loanapplication.domain.ApplicationNumberTest` | 13 | 0 |
| `loanapplication.domain.CreditPolicyTest` | 15 | 0 |
| `loanapplication.domain.CreditScoreTest` | 6 | 0 |
| `loanapplication.domain.LoanApplicationEdgeCasesTest` | 14 | 0 |
| `loanapplication.domain.LoanApplicationStatusTest` | 138 | 0 |
| `loanapplication.domain.LoanApplicationTest` | 18 | 0 |
| `loanapplication.domain.amortization.AmortizationCalculatorTest` | 4 | 0 |
| `loanapplication.infrastructure.in.event.LoanApplicationOutboxListenerTest` | 4 | 0 |
| `loanapplication.infrastructure.in.rest.controller.LoanApplicationControllerWebMvcTest` | 10 | 0 |
| `loanapplication.infrastructure.out.metrics.LoanApplicationMetricsRecorderTest` | 4 | 0 |
| `loanapplication.infrastructure.out.riskbureau.RestRiskBureauAdapterContractTest` | 5 | 0 |
| `loanapplication.infrastructure.out.riskbureau.RestRiskBureauAdapterResilienceTest` | 6 | 0 |
| `loanapplication.infrastructure.out.riskbureau.SimulatedRiskBureauAdapterContractTest` | 5 | 0 |
| `notification.application.RegisterNotificationServiceTest` | 4 | 0 |
| `notification.infrastructure.in.messaging.LoanApplicationEventsKafkaConsumerTest` | 2 | 0 |
| `shared.application.OutboxServicesTest` | 6 | 0 |
| `shared.domain.kernel.AggregateRootTest` | 5 | 0 |
| `shared.domain.model.DocumentNumberTest` | 11 | 0 |
| `shared.domain.model.EmailTest` | 10 | 0 |
| `shared.domain.model.MoneyTest` | 8 | 0 |
| `shared.domain.model.PersonNameTest` | 9 | 0 |
| `shared.domain.model.PhoneNumberTest` | 12 | 0 |
| `shared.domain.utils.ValidateTest` | 4 | 0 |
| `shared.infrastructure.messaging.KafkaMessageBrokerAdapterContractTest` | 2 | 0 |
| `shared.infrastructure.messaging.RabbitMessageBrokerAdapterContractTest` | 2 | 0 |
| `shared.infrastructure.observability.BackgroundNoiseObservationConfigTest` | 3 | 0 |
| `shared.infrastructure.observability.ObservedUseCaseDecoratorTest` | 2 | 0 |
| `shared.infrastructure.outbox.InMemoryOutboxAdapterContractTest` | 5 | 0 |
| `shared.infrastructure.outbox.jpa.OutboxJpaAdapterMySqlContractTest` | 5 | 0 |
| `shared.infrastructure.outbox.jpa.OutboxJpaAdapterPostgreSqlContractTest` | 5 | 0 |
| `shared.infrastructure.security.ProviderJwtAuthenticationConverterTest` | 3 | 0 |
| `shared.infrastructure.transaction.TransactionalUseCaseDecoratorTest` | 1 | 0 |
| `survey.application.AnswerSurveyServiceTest` | 4 | 0 |
| `survey.domain.SurveyTest` | 17 | 0 |

La cobertura de JaCoCo (domain y application) está en [`coverage/index.html`](coverage/index.html).
