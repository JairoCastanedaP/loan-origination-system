# Roadmap de entregas y evolución de arquitectura

## 1. Propósito

Este roadmap muestra cómo evoluciona el Loan Origination System, fase por fase. La aplicación crece de adentro hacia afuera: primero el dominio y los casos de uso, que no dependen de ninguna tecnología, y después los adaptadores que los conectan con el mundo exterior. Los requerimientos están en `01-analisis-de-requerimientos.md`.

## 2. Flujo de trabajo

- **Una rama por fase:** `architecture/NN-nombre`, creada desde `develop`.
- Al cerrar una fase: compila, pasan las pruebas (`./mvnw verify`) → merge a `develop`. Al final: merge a `main` y tag `mvp-final`.
- El dominio y la aplicación nunca importan clases de Spring, JPA ni de otra librería de infraestructura.
- Credenciales y datos de conexión siempre en variables de entorno (`.env`), nunca en el repositorio.

## 3. Fases

| N.º | Rama | Resultado | Estado |
|---|---|---|---|
| 00 | architecture/00-project-foundation | Proyecto Spring Boot base, paquetes hexagonales, requerimientos y roadmap | ✅ |
| 01 | architecture/01-domain-foundation | Base del dominio: `AggregateRoot`, `DomainEvent`, validaciones, excepciones y VOs compartidos, con sus pruebas | ✅ |
| 02 | architecture/02-credit-domain | `CreditProduct`, `Customer` y `LoanApplication` con estados, observaciones, recomendación, cuota y plan de pagos | ✅ |
| 02b | architecture/02b-feature-packages | Reorganización por módulo de negocio (`loanapplication`, `customer`, `creditproduct`, `shared`...) | ✅ |
| 03 | architecture/03-domain-testing | Pruebas unitarias del dominio y reglas de arquitectura | ✅ |
| 04a | architecture/04a-use-cases-intake | `Survey`, casos de uso de cliente y producto, y de la solicitud hasta el pago del estudio | ✅ |
| 04b | architecture/04b-use-cases-review | Casos de uso de evaluación, observaciones, decisión, desembolso, cancelación, consultas y encuesta | ✅ |
| 05 | architecture/05-rest-adapter | API REST v1, DTOs, manejo de errores, Swagger y adaptadores temporales en memoria | ✅ |
| 06 | architecture/06-persistence-adapters | PostgreSQL con Spring Data JPA, perfiles `postgres`/`memory`, seguimiento (RF-19) y estadísticas (RF-22) | ✅ |
| 07 | architecture/07-integrations | Eventos de la solicitud a Kafka, consumidor de notificaciones y job de vencimiento | ✅ |
| 08 | architecture/08-rubric-alignment | Ajustes a la rúbrica: decorador transaccional, consumidor idempotente, contract test, JaCoCo, Actuator y CI | ✅ |
| 09 | architecture/09-integrations-packaging | Imagen Docker de la app, CI/CD, central de riesgo REST con Resilience4j y release v1.0.0 | ✅ |
| 10 | architecture/10-observability | Observabilidad con OpenTelemetry: trazas, métricas y logs correlacionados; Grafana con dashboard como código. Release v1.1.0 | ✅ |
| 11 | architecture/11-outbox-rabbitmq | Patrón Outbox para publicar eventos sin perderlos y RabbitMQ como broker intercambiable con Kafka. Release v1.2.0 | ✅ |
| 12 | architecture/12-security | Seguridad OAuth2: la API valida JWT de Keycloak y de Spring Authorization Server a la vez, con roles por ruta y la atribución del comité en el dominio. Release v1.3.0 | ✅ |
| 13 | architecture/13-nosql | MongoDB como segundo motor de persistencia sobre un puerto existente | ⏳ |

## 4. Detalle de las fases

### 00 — Proyecto base

- Proyecto generado con Spring Initializr: Maven, Java 25, Spring Boot 4.1.2 (luego 4.1.4, en la fase 09), `groupId` `com.co.bank.credit`, `artifactId` `loan-origination-system`.
- Dependencias mínimas: Spring Web MVC y Validation. Cada dependencia de infraestructura entra en la fase que la usa.
- Paquete base `com.co.bank.credit.loan_origination_system` con las carpetas `domain`, `application` e `infrastructure` (reorganizado por módulo en la fase 02b).
- Documentos `01-analisis-de-requerimientos.md` y `02-roadmap.md`.

### 01 — Base del dominio

- `AggregateRoot` con registro y extracción de eventos (`pullDomainEvents`).
- `DomainEvent` con identificador y fecha de ocurrencia.
- `Validate` con validaciones reutilizables (no nulo, no vacío, longitud, rango).
- Jerarquía de excepciones: `DomainException`, `ValueObjectException`, `BusinessRuleException`.
- VOs compartidos: `Money`, `Email`, `PhoneNumber`, `DocumentNumber` (con `DocumentType`: CC, CE, PA), `FirstName`, `LastName`.
- `AggregateRoot<ID>` compara por identidad: dos agregados con el mismo id son el mismo agregado.
- `Money` siempre tiene 2 decimales con redondeo `HALF_EVEN`, moneda COP por defecto y nunca es negativo.
- `PhoneNumber` acepta números colombianos de 10 dígitos (celular `3XX` o fijo `60X`), con o sin `+57`.
- Pruebas unitarias de cada VO, de `Validate` y de `AggregateRoot` (59 pruebas, sin Spring).

### 02 — Dominio de crédito

- `CreditProduct` con `InterestRate` (E.A. y su tasa mensual equivalente), rango de `Term` y de `Money`, tarifa de estudio, `RequirementType` exigidos y activación.
- `Customer` con documento, nombres, contacto e ingreso mensual.
- `LoanApplication` como raíz de agregado:
  - Al crearse copia las condiciones del producto (tasa, tarifa y requisitos), para que un cambio posterior del producto no altere solicitudes en curso.
  - `LoanApplicationStatus.transitionTo(...)` controla las 11 transiciones del diagrama.
  - Requisitos cargados (`SubmittedRequirement`), pago del estudio (`StudyFeePayment`), observaciones con fecha límite (`Observation`), evaluación (`RiskAssessment`), decisión (`Decision`), plan de pagos y desembolso.
  - Recibe la fecha (`now`) como parámetro: el dominio no lee el reloj del sistema.
- `CreditPolicy` concentra los parámetros configurables y las reglas RN-05 a RN-08; `CreditPolicy.standard()` trae los valores aprobados.
- `AmortizationCalculator` (servicio de dominio) calcula la cuota fija y el plan de pagos; la última cuota ajusta el redondeo para que el capital pagado sea exactamente el monto prestado.
- Eventos de dominio (`record`): `LoanApplicationStatusChanged` en cada transición (para el seguimiento) y `Submitted`, `Observed`, `Remediated`, `Approved`, `Rejected`, `Disbursed`, `Expired` (para notificaciones).
- RN-12 (una solicitud abierta por cliente y producto) necesita consultar otras solicitudes: la valida el caso de uso en la fase 04.
- Pruebas de las reglas principales y del cálculo de la cuota contra valores de referencia (79 pruebas en total).

### 02b — Paquetes por módulo de negocio

- Se alinea la estructura con la vista en clase: cada módulo (`loanapplication`, `customer`, `creditproduct`, `survey`, `statistics`) tiene su propio `domain`, `application` e `infrastructure`.
- Lo común pasa a `shared`: `domain/kernel` (`AggregateRoot`, `DomainEvent`), `domain/model` (VOs), `domain/utils` (`Validate`), `domain/exception`, `application/exception` y `application/port/out` (`PublishDomainEventsPort`).
- Solo se mueven paquetes; la lógica no cambia y las 79 pruebas siguen pasando.

### 03 — Pruebas del dominio

- Pruebas de los VOs de crédito: `InterestRate` (tasa mensual equivalente y su vuelta a E.A.), `Term`, `CreditProductId`, `ApplicationNumber` y `CreditScore`.
- Pruebas de `CreditProduct` (límites de RN-01, activación, rangos inconsistentes, copia defensiva de requisitos) y de `Customer`.
- `LoanApplicationStatusTest` recorre las 121 combinaciones de estados contra una tabla escrita a mano del diagrama: 14 transiciones permitidas y 107 rechazadas.
- Casos límite:
  - Score exactamente 500 y capacidad exactamente 40% aprueban; 499 o 40,01% no. El porcentaje se redondea a 4 decimales, así que 40,004% cuenta como 40%.
  - Un monto de exactamente 50.000.000 lo decide el analista; con un centavo más va al comité (RN-07).
  - Subsanar justo en la fecha límite se permite; un segundo después la solicitud solo puede vencer (RN-08).
- Reglas de arquitectura con ArchUnit (`HexagonalArchitectureTest`), que hacen fallar `./mvnw verify` si:
  - Una capa depende de otra en sentido contrario (infraestructura → aplicación → dominio).
  - El dominio usa algo distinto de `java.*` y del propio dominio.
  - La aplicación usa Spring, Jakarta, Hibernate o Lombok, o algo fuera de la infraestructura usa Spring.
  - `shared` depende de un módulo de negocio, o un módulo usa los adaptadores o servicios de otro.
  - Los eventos no son `record` que implementan `DomainEvent`, o los puertos no son interfaces.
- Las reglas de capas que aún están vacías se activan solas cuando aparecen sus primeras clases.
- 330 pruebas en total.

### 04a — Casos de uso: radicación

Se limita a lo visto en clase hasta la sesión 06.

- Dominio `Survey` con `Rating` (1 a 5) y el evento `SurveyAnswered`. Solo se responde con la solicitud en estado terminal (RN-13).
- `shared/application`:
  - `ApplicationException` y sus subclases: `InvalidCommandException`, `ResourceNotFoundException` y `ResourceAlreadyExistsException`.
  - `Require`, que valida la presencia de datos en los `Command` y `Query`.
  - `PublishDomainEventsPort`.
- Casos de uso:

| Módulo | Caso de uso | RF |
|---|---|---|
| customer | `RegisterCustomerUseCase` (documento único), `FindCustomerByIdUseCase`, `FindCustomerByDocumentUseCase` | RF-01, RF-02 |
| creditproduct | `CreateCreditProductUseCase`, `FindCreditProductByIdUseCase` | RF-03 |
| loanapplication | `CreateLoanApplicationUseCase` (RN-12 y número consecutivo), `AttachRequirementUseCase`, `SubmitLoanApplicationUseCase`, `RegisterStudyFeePaymentUseCase` | RF-04 a RF-08 |

- Puertos de salida: `XxxCommandPort` (agregado), `XxxQueryPort` (vistas `record` de solo lectura) y `ApplicationNumberGeneratorPort`.
- Los servicios no usan Spring y reciben un `java.time.Clock`. El año del número de solicitud se toma en la zona horaria del reloj: en Bogotá, el 31 de diciembre a las 23:30 todavía es el año anterior.
- Antes de tomar un número consecutivo se validan el cliente, el producto, RN-12 y RN-01. Así una solicitud rechazada no consume número.
- Las pruebas de los servicios usan dobles de prueba en memoria dentro de `src/test`; no hay adaptadores en `src/main` todavía.
- 367 pruebas en total.

### 04b — Casos de uso: estudio y cierre

| Módulo | Caso de uso | RF |
|---|---|---|
| loanapplication | `AssessRiskUseCase`: score de la central (`RiskBureauPort`), ingreso del cliente y recomendación | RF-09, RF-10, RF-10a |
| loanapplication | `ObserveLoanApplicationUseCase`, `RemediateLoanApplicationUseCase`, `ResumeReviewUseCase` | RF-11, RF-12 |
| loanapplication | `ExpireOverdueLoanApplicationsUseCase` (lo ejecutará un job en la fase 07) | RF-13 |
| loanapplication | `EscalateToCommitteeUseCase`, `ApproveLoanApplicationUseCase`, `RejectLoanApplicationUseCase` | RF-14, RF-15 |
| loanapplication | `FindPaymentPlanUseCase`, `DisburseLoanApplicationUseCase`, `CancelLoanApplicationUseCase` | RF-16, RF-17, RF-18 |
| loanapplication | `FindLoanApplicationByIdUseCase`: detalle con requisitos, observaciones, evaluación, decisión y plan | — |
| survey | `AnswerSurveyUseCase`: una sola vez por solicitud y solo si está cerrada | RF-21 |

- Los casos de uso que modifican una solicitud extienden `LoanApplicationActionService`, que concentra el flujo común: cargar, ejecutar la acción del dominio, guardar y publicar los eventos.
- `CreditPolicy` llega a los servicios por constructor. En la fase 06 se construirá desde `application.properties`, así los umbrales serán configurables sin tocar el código.
- Puertos nuevos: `RiskBureauPort`, `LoanApplicationQueryPort` (vista `LoanApplicationView`) y `SurveyCommandPort`.
- Si una acción falla, no se guarda nada ni se publican eventos.
- 384 pruebas en total.
- Quedan para fases posteriores: seguimiento (RF-19, Cassandra), notificaciones (RF-20, RabbitMQ), estadísticas (RF-22) y CSV (RF-23, RF-24).

### 05 — Adaptador REST

Sigue el diseño de la clase 07 del curso (*Adapter In*).

- Por módulo, en `infrastructure/in/rest`:
  - `XxxController`: interfaz con la documentación de Swagger.
  - `XxxControllerImpl`: implementación con `@RestController`.
  - DTOs `record` de entrada (validados con Jakarta) y de salida, más un mapper estático.
- `shared/infrastructure/web`:
  - `Response<T>` con `Header`, el sobre común de las respuestas exitosas.
  - `GenericController`: 200, 201 con cabecera `Location` y 204.
  - `GlobalExceptionHandler` y `ErrorResponse`.
- Códigos HTTP:

| Situación | Código |
|---|---|
| DTO inválido, JSON mal formado, id con formato inválido, Value Object inválido | 400 |
| Recurso inexistente | 404 |
| Documento ya registrado, encuesta ya respondida | 409 |
| Regla de negocio incumplida; el campo `code` dice cuál (`RN-12`, `RN-07`…) | 422 |

- Las acciones del flujo son `POST` sobre subrecursos de la solicitud (`/submission`, `/risk-assessment`, `/approval`…) y responden 204. El estado se consulta con `GET /api/v1/loan-applications/{id}`.
- Configuración:
  - `XxxConfig` con `@Bean` por módulo: los servicios siguen sin anotaciones de Spring.
  - `CreditPolicy` se lee de `app.credit-policy.*` en `application.properties`.
  - El `Clock` usa la zona `app.time-zone` (America/Bogota).
- Adaptadores temporales, para que la aplicación arranque y se pueda probar en Swagger antes de la fase 06:
  - Repositorios en memoria por módulo, que la fase 06 reemplaza por JPA.
  - Central de riesgo simulada: el score son los tres últimos dígitos del documento (CC 1020304750 → 750). La fase 07 la reemplaza por un cliente REST.
  - Publicador de eventos que los escribe en el log. La fase 07 lo reemplaza por RabbitMQ.
- Swagger UI en `/swagger-ui.html` y OpenAPI en `/v3/api-docs` (springdoc 3.2.1).
- `LoanOriginationApiTest` recorre la API de punta a punta con MockMvc: flujo completo hasta la encuesta y cada tipo de error.
- 394 pruebas en total.

### 06 — Persistencia, seguimiento y estadísticas

Sigue el diseño de la clase 08 del curso (*Adapters - Integrations*).

- **Perfiles:**
  - `postgres`, el perfil por defecto: adaptadores JPA en `infrastructure/out/persistence/jpa` de cada módulo.
  - `memory`: los adaptadores en memoria, para correr sin base de datos. Las pruebas usan este perfil.
- **PostgreSQL 16** con `docker-compose.yml`. Las credenciales están en `.env`, que no se versiona (plantilla: `.env.example`), y Spring lo lee con `spring.config.import`.
- **Tablas:**
  - `customers`, `credit_products` (+ requisitos) y `surveys`.
  - `loan_applications`, con tablas hijas para requisitos, observaciones y cuotas del plan. El pago, la evaluación, la decisión y el desembolso son columnas que quedan en NULL mientras no existan.
  - `application_number_sequences`: consecutivo anual con bloqueo pesimista (`PESSIMISTIC_WRITE`), para que dos solicitudes simultáneas no tomen el mismo número.
- **Auditoría técnica** en `AuditableJpaEntity` (`record_created_at`, `record_updated_at`) con `@PrePersist` y `@PreUpdate`.
- **Eventos de dominio:** se publican como eventos de Spring (`SpringDomainEventPublisher`), como en la clase 08.
- **Seguimiento (RF-19):**
  - `LoanApplicationStatusChangedListener` recibe `LoanApplicationStatusChanged` y llama a `RecordStatusChangeUseCase`.
  - El historial se guarda en `loan_application_status_history`.
  - Se consulta con `GET /api/v1/loan-applications/{id}/status-history`.
- **Estadísticas (RF-22):** `GET /api/v1/statistics` devuelve las solicitudes por estado y por producto, la tasa de aprobación, el monto promedio, el tiempo promedio de respuesta y los motivos de rechazo.
- **Productos de ejemplo** (Libre inversión y Vehículo), con ids fijos, que se cargan al arrancar si no existen (`app.seed.enabled`).
- **Decisiones del 2026-12-21:**
  - El seguimiento va en PostgreSQL en lugar de Cassandra.
  - La mensajería será Kafka en lugar de RabbitMQ.
- **Verificación:** se recorrió el flujo completo por HTTP contra PostgreSQL, hasta la encuesta. 395 pruebas en total.

### 07 — Kafka y job de vencimiento

Sigue el diseño de la clase 09 del curso (*Kafka Adapter*).

- `docker-compose.yml` suma Kafka 3.9 (hoy 4.3) en modo KRaft, sin Zookeeper (puerto 9092), y Kafka UI (puerto 7086).
- **Publicación:**
  - `LoanApplicationEventKafkaPublisher` es un adaptador de salida que escucha los eventos de dominio (eventos de Spring).
  - Publica los de la solicitud en el tópico `loan-application-events` como JSON (`LoanApplicationEventMessage`), con el id de la solicitud como clave para conservar el orden.
  - Si Kafka no responde, el error se registra en el log y la operación de negocio no se afecta: el envío falla en máximo 3 segundos.
- **Notificaciones (RF-20):** `LoanApplicationNotificationKafkaListener` es un adaptador de entrada `@KafkaListener` que consume el tópico y registra en el log el aviso al cliente (radicada, observada, aprobada, negada, desembolsada, vencida). Un envío real por correo o SMS sería otro adaptador.
- **Job de vencimiento (RF-13):** `ExpireOverdueLoanApplicationsJob` es un adaptador de entrada `@Scheduled` que ejecuta `ExpireOverdueLoanApplicationsUseCase` cada hora (`app.jobs.expire-overdue.cron`).
- **Configuración:** `app.kafka.enabled` (variable `KAFKA_ENABLED`) apaga Kafka. El perfil `memory` y las pruebas no usan Kafka.
- **Verificación:** se recorrió el flujo contra PostgreSQL y Kafka reales: cada evento llegó al tópico y el consumidor generó las notificaciones. 399 pruebas en total.

### Colección de peticiones

- `api-requests/`: colección de Bruno (formato OpenCollection YAML, como la del curso) con 41 peticiones en 4 carpetas: flujo aprobado, observación y negación, consultas y errores.
- Las variables de la colección (`BASE_URL`, `PRODUCT_ID`…) y los scripts guardan los ids entre peticiones. El documento del cliente se genera en cada ejecución y termina en 750 o en 450 para obtener el score deseado de la central simulada.
- Se ejecutó completa contra la API: todas las respuestas fueron las esperadas.

### 08 — Ajustes a la rúbrica de calificación

- **Services:** `TransactionalUseCaseDecorator` (en `shared/infrastructure/transaction`) envuelve cada caso de uso en una transacción mediante un `BeanPostProcessor`. Application sigue sin Spring. Con el perfil `memory` ejecuta sin transacción.
- **Driving:**
  - Nuevo módulo `notification`. `LoanApplicationEventsKafkaConsumer` invoca `RegisterNotificationUseCase`.
  - Es idempotente: el `eventId` es la llave de `customer_notifications` y el caso de uso descarta eventos ya procesados.
  - Errores: 2 reintentos y luego `loan-application-events.DLT`.
  - Consulta: `GET /loan-applications/{id}/notifications`.
- **Testing:**
  - Contract test `CustomerPersistenceContractTest`, heredado por la implementación en memoria y por la JPA con PostgreSQL en Testcontainers.
  - JaCoCo sobre domain y application, con mínimo de 70 % (hoy 94 %).
  - Reportes en `docs/reports/`.
- **Otros:** Actuator (`/actuator/health`, `info`, `metrics`) y GitHub Actions (`.github/workflows/ci.yml`).
- 416 pruebas en total.
- **Segunda base de datos (MySQL):**
  - Perfil `mysql` con `application-mysql.properties` (puerto 3307) y servicio `mysql` en `docker-compose.yml`, que solo arranca con `docker compose --profile mysql up -d`.
  - Los mismos adaptadores JPA atienden a `postgres` y a `mysql` (`@Profile({"postgres", "mysql"})`). No se duplican entidades, mappers ni adaptadores: el adaptador es por tecnología (JPA), no por motor, y Hibernate resuelve el dialecto.
  - Ajuste de portabilidad: `last_value` es palabra reservada en MySQL 8, así que la columna se declara citada (`` `last_value` ``) y Hibernate la cita según el dialecto. En PostgreSQL la columna no cambia.
  - `CustomerJpaAdapterMySqlContractTest`: el mismo contrato y el mismo adaptador, contra MySQL con Testcontainers.
  - Se ejecutó la colección completa de Bruno (41 peticiones) contra MySQL con las respuestas esperadas.
  - 421 pruebas en total.
- **Presentación** (`docs/sustentacion-loan-origination-system.pptx`):
  - 20 diapositivas con paleta y formato propios, sin referencias a material externo, para usarla también como pieza de portafolio.
  - Incluye una vista detallada del hexágono: puertos en las aristas, adaptadores reales y dobles de prueba (en línea punteada) en cada sector, y los sistemas externos (cliente, Kafka, PostgreSQL o MySQL).
  - Cubre MySQL como segundo motor y el argumento de un adaptador por tecnología. El guion de cada diapositiva está en las notas del orador.

### 09 — Integraciones y empaquetado

Rama `architecture/09-integrations-packaging`. Se planeó en cuatro partes, cada una con su commit; las tres primeras forman la **v1.0.0**.

**1. Imagen Docker de la app (RNF-09)** ✅

- `Dockerfile` multi-stage:
  - Compila con `eclipse-temurin:25-jdk`, con caché de Maven, y corre con `eclipse-temurin:25-jre-alpine`.
  - Usa las capas de Spring Boot (`jarmode=tools extract --layers`): al cambiar el código solo se reconstruye la capa de la aplicación.
  - Corre con un usuario sin privilegios, ajusta la memoria de la JVM al contenedor y tiene `HEALTHCHECK` contra `/actuator/health`.
  - Las pruebas no corren dentro de la imagen; las ejecuta el pipeline antes.
- `.dockerignore`: `.env` nunca entra a la imagen; las credenciales llegan como variables de entorno.
- Servicio `app` en `docker-compose.yml`, con el perfil de Compose `app`: `docker compose --profile app up -d` levanta la API con PostgreSQL y Kafka.
  - **Una imagen, tres perfiles:** `APP_PROFILE=postgres | mysql | memory` elige el perfil de Spring al arrancar, sin reconstruir.
  - Dependencias opcionales (`required: false`): la API espera a PostgreSQL, MySQL o Kafka solo si están levantados.
  - Kafka tiene healthcheck, para que la API no arranque antes que el broker.
- Verificación: con la misma imagen se ejecutó la colección completa de Bruno (41 peticiones) con los perfiles `postgres`, `mysql` y `memory`, con las respuestas esperadas.

- Después, el `Dockerfile`, el `.dockerignore` y el `docker-compose.yml` se documentaron paso a paso (qué hace cada instrucción y por qué).

**2. Pipeline CI/CD** ✅

- `.github/workflows/ci.yml` en cinco etapas encadenadas:
  1. **Build y pruebas:** `./mvnw clean verify` con todas las pruebas y la cobertura de JaCoCo; publica los reportes y guarda el jar.
  2. **Imagen y escaneo:** construye la imagen una sola vez (Buildx con caché de GitHub) y la escanea con **Trivy**. El reporte completo va a la pestaña *Security* (SARIF) y el job falla si hay vulnerabilidades HIGH o CRITICAL que ya tengan corrección.
  3. **E2E:** matriz con los perfiles `postgres`, `mysql` y `memory`. Cada uno carga la imagen construida, levanta el entorno con `docker compose ... --wait` y ejecuta la colección de Bruno con su CLI. Publica el resultado en JUnit y HTML.
  4. **Publicación:** en `main` y en tags `v*` sube a **GitHub Container Registry** la misma imagen, sin reconstruirla, con los tags que calcula `docker/metadata-action`. Usa el `GITHUB_TOKEN`, sin secretos extra.
  5. **Release:** en tags `v*` crea el **GitHub Release** con el jar y notas generadas desde los commits.
- Permisos mínimos por job, `concurrency` para cancelar ejecuciones viejas de la misma rama y actions de terceros fijadas por SHA (Dependabot las actualiza).
- `.github/workflows/codeql.yml`: **CodeQL** con las consultas `security-extended` en cada push y PR a `main`/`develop` y cada lunes.
- `.github/dependabot.yml`: PRs semanales hacia `develop` para Maven (parches y menores agrupados), el `Dockerfile`, `docker-compose.yml` y las actions.
- **Aserciones en la colección de Bruno:** las 41 peticiones validan el código HTTP esperado y, en las clave, la recomendación (`APPROVE`, `REJECT`) o la regla (`RN-01`, `RN-02`, `RN-09a`): 48 aserciones. La petición de salud ya no tiene el puerto fijo (variable `HOST_URL`).
- **Lo que encontró el escaneo** y se corrigió antes de activar la compuerta (19 hallazgos HIGH/CRITICAL corregibles → 0):
  - Tomcat 11.0.27 (una CRITICAL): Spring Boot 4.1.2 → **4.1.4**, que trae Tomcat 11.0.30. Las 421 pruebas siguen pasando.
  - `snappy-java` y `lz4-java`, que llegan con `kafka-clients`: versiones corregidas en `dependencyManagement` del `pom.xml`.
  - Paquetes de Alpine (openssl, busybox): `apk upgrade --no-cache` en la etapa final del `Dockerfile` (la imagen pasa de 475 a 489 MB).
- Verificación local: `actionlint` sin errores y el job E2E ensayado con los mismos comandos en los tres perfiles: 41/41 peticiones y 48/48 aserciones en cada uno.

**3. Central de riesgo REST con Resilience4j** ✅

- **Central simulada como servicio real:** contenedor `risk-bureau` (WireMock 3.13) en `docker-compose.yml`, con los stubs de `risk-bureau-stub/mappings`:
  - `GET /scores/{documento}` responde el score calculado con plantillas: los tres últimos dígitos del documento, igual que el adaptador simulado.
  - Un documento sin tres dígitos finales responde 404 (sin historial).
- **`RestRiskBureauAdapter`**, segundo adaptador del `RiskBureauPort`, con `RestClient`:
  - Timeouts de conexión (1 s) y de lectura (2 s).
  - **Retry** de Resilience4j: hasta 3 intentos con espera exponencial, solo ante fallas transitorias (sin conexión, timeout, 5xx).
  - **Circuit breaker**: con 50 % de fallos en los últimos 10 intentos (mínimo 5) se abre 30 s y responde sin llamar; luego deja pasar 2 llamadas de prueba.
  - Hacia la aplicación solo salen excepciones del puerto: `RiskBureauUnavailableException` (503, `RISK_BUREAU_UNAVAILABLE`) y `CreditHistoryNotFoundException` (404). El caso de uso no sabe que hay HTTP.
  - `ServiceUnavailableException` en `shared` permite al manejador global responder 503 sin depender del módulo de solicitudes (regla de ArchUnit).
- **Plug & Play:** `app.risk-bureau.mode` (`RISK_BUREAU_MODE`) elige `simulated` o `rest` en `RiskBureauConfig`. Con `./mvnw` el modo por defecto es `simulated`; la API en contenedor usa `rest`.
- **Observabilidad:** el estado del circuito aparece en `/actuator/health` sin marcar la app como caída, y además en `/actuator/circuitbreakers`, `/actuator/retries` y en las métricas.
- **Pruebas** (17 nuevas, 438 en total):
  - `RiskBureauPortContractTest`: la misma suite contra el adaptador simulado y contra el REST con WireMock cargando los stubs de `risk-bureau-stub` (prueba también la central simulada).
  - `RestRiskBureauAdapterResilienceTest`, con la configuración real de Resilience4j: reintento hasta recuperarse, 3 intentos y 503, timeout de lectura, 404 sin reintento ni falla registrada, y circuito abierto que rechaza sin llamar.
  - `RiskBureauUnavailableApiTest`: con la central caída, la API responde 503 y la solicitud no cambia de estado.
- **CI:** el E2E de los perfiles `postgres` y `mysql` usa la central REST; `memory` usa la simulada.

**4. CSV (RF-23 y RF-24)** — pasa a una versión posterior

- Carga de productos desde CSV y exportación de estadísticas. Son requisitos *Could* del análisis y no los exige la rúbrica; se dejan fuera de la v1.0.0 para cerrar la entrega con el pipeline completo.

**Cierre: versión 1.0.0**

- `pom.xml` en `1.0.0`; `/actuator/info` muestra la versión (`info.app.version=@project.version@`).
- Fusión de la fase en `develop` y en `main`. El push a `main` ejecuta el pipeline completo y publica la imagen en GHCR (`latest` y `sha-…`).
- El tag `v1.0.0` publica la imagen `1.0.0` y crea el GitHub Release con el jar y las notas.
- README: insignia de versión enlazada a los releases.

### 10 — Observabilidad con OpenTelemetry

Objetivo: poder responder qué pasó con cualquier petición y por qué, con las tres señales (trazas, métricas y logs) unidas por el `traceId`, usando el estándar de la industria (OpenTelemetry/OTLP) y sin que el dominio ni los casos de uso conozcan la instrumentación.

- **Exportación OTLP:** `spring-boot-starter-opentelemetry` (Micrometer Tracing con el puente a OpenTelemetry y Micrometer OTLP). Trazas, métricas y logs van al colector en `OTLP_ENDPOINT`. Apagada por defecto (`OTLP_EXPORT_ENABLED=false`) para que las pruebas, el CI y `./mvnw` sin colector no dependan de él.
- **Trazas distribuidas:**
  - HTTP de entrada (filtro de observación de Spring) y `RestClient` hacia la central de riesgo.
  - Un span por caso de uso con `ObservedUseCaseDecorator`, aplicado junto al decorador transaccional (la observación queda por fuera, así incluye el commit).
  - Un span por consulta SQL con `datasource-micrometer`, sin los valores de los parámetros.
  - Kafka con `observation-enabled`: el `traceparent` viaja en los headers y la traza sigue del productor al consumidor de notificaciones.
  - Muestreo del 100 % configurable con `TRACING_SAMPLING_PROBABILITY`.
- **Métricas:**
  - RED de la API (`http.server.requests`) y de cada caso de uso (`loan.use-case`), con histogramas para percentiles.
  - De negocio en `LoanApplicationMetricsRecorder` (adaptador que escucha los eventos de dominio): `loan.applications.transitions{from,to}`, montos aprobados por analista o comité y montos desembolsados. Las series se crean en cero al arrancar para que `increase()` no pierda el primer incremento.
  - Dependencias: circuit breaker, cliente HTTP, consultas y conexiones JDBC, productor y consumidor de Kafka.
- **Logs:** JSON con formato ECS en contenedor (`LOG_FORMAT`), con `traceId` y `spanId`. `OpenTelemetryLogsConfig` instala el appender de OpenTelemetry en Logback para enviarlos a Loki.
- **Correlación hacia el cliente:** header `X-Trace-Id` en todas las respuestas (`TraceIdResponseFilter`) y `traceId` en el cuerpo de los errores.
- **Kubernetes:** probes en `/livez` y `/readyz`.
- **Stack local:** servicio `observability` en `docker-compose.yml` (perfil `observability`) con `grafana/otel-lgtm`: colector OpenTelemetry, Prometheus, Tempo, Loki y Grafana. Dashboard provisionado como código en `observability/grafana`: negocio, RED de la API, casos de uso, dependencias, trazas lentas o con error y logs WARN/ERROR.
- **Arquitectura:** nueva regla de ArchUnit: Micrometer y OpenTelemetry solo en `infrastructure`.
- **Ajuste encontrado en el camino:** un método HTTP no soportado respondía 500; ahora responde 405.
- **Pruebas nuevas:** `ObservedUseCaseDecoratorTest`, `LoanApplicationMetricsRecorderTest` y `ObservabilityApiTest` (traceId en header y errores, un traceId por petición, timer por caso de uso y resultado, probes y 405).

**Hallazgo que muestran las trazas** (para la fase 11): en la radicación, los envíos a Kafka ocurren antes de los `insert`/`update` de la transacción. Si la transacción falla después, el evento ya salió; si Kafka falla, el cambio se guarda pero el evento se pierde. Es el problema de la doble escritura que resuelve el patrón **Outbox**. Además, en la evaluación de riesgo la conexión a la base queda tomada mientras se espera a la central (3,6 s con la central caída y sus reintentos).

**Cierre: versión 1.1.0**

- `pom.xml` en `1.1.0`. Fusión en `develop` y `main`, y tag `v1.1.0`, que publica la imagen y el release.

### 11 — Transactional Outbox y RabbitMQ

Objetivo: que ningún evento se pierda ni se publique sin que el cambio de negocio se haya confirmado, y que el broker se pueda cambiar sin tocar la aplicación. Resuelve el hallazgo de la fase 10: el envío a Kafka ocurría antes del commit.

- **Outbox en `shared`:**
  - Puertos de salida: `OutboxPort` (la tabla) y `MessageBrokerPort` (el broker).
  - Casos de uso: `EnqueueOutboxMessageUseCase`, `RelayOutboxMessagesUseCase` y `PurgeOutboxMessagesUseCase`, con sus servicios sin Spring.
  - `MessagePublicationException` cuando el broker no confirma.
- **Escritura en la misma transacción:** `LoanApplicationOutboxListener` (reemplaza al publicador directo de Kafka) escucha los eventos de dominio, los convierte en `LoanApplicationEventMessage` y los encola. Corre síncrono dentro del caso de uso, como el seguimiento de estados: si la transacción se revierte, el mensaje tampoco queda.
- **Persistencia:**
  - `OutboxJpaAdapter`: tabla `outbox_messages` con índice para pendientes. Toma los pendientes con `SELECT … FOR UPDATE SKIP LOCKED`, así varias instancias no publican lo mismo.
  - `InMemoryOutboxAdapter` para el perfil `memory`.
- **Relay** (`OutboxRelayScheduler`):
  - Cada 500 ms publica lotes de 50, del más antiguo al más reciente, y se detiene en el primer fallo para no desordenar los eventos.
  - Entrega "al menos una vez"; el consumidor es idempotente por `eventId`.
  - Purga diaria de los publicados de más de 7 días.
  - Avisa una sola vez en el log cuando el broker cae y cuando vuelve.
- **Brokers** (`app.messaging.broker` = `MESSAGING_BROKER`: `kafka` | `rabbitmq` | `none`):
  - **Kafka:** `KafkaMessageBrokerAdapter` espera el acuse; el productor es idempotente con `acks=all`.
  - **RabbitMQ:** `RabbitMessageBrokerAdapter` usa publisher confirms y `mandatory` (un mensaje que no llega a ninguna cola cuenta como fallo). `RabbitMqConfig` declara la topología como código: exchange topic, cola de notificaciones, dead letter exchange y cola `.dlq`. El indicador de salud de RabbitMQ solo aparece cuando es el broker elegido.
  - **Consumidores:** `LoanApplicationEventsRabbitConsumer` se suma al de Kafka, con el mismo caso de uso. Comparten `LoanApplicationEventPayloadParser`.
  - Propiedad renombrada: `app.kafka.enabled` → `app.messaging.broker`; `app.kafka.topics.*` → `app.messaging.destinations.*`.
- **Observabilidad:**
  - El outbox guarda el `traceparent` de la petición y la publicación abre un span hijo (`TraceContextPropagation`). En Tempo la traza sigue: petición → commit → `outbox publish` → broker → consumidor.
  - `BackgroundNoiseObservationConfig` descarta las pasadas del relay y el SQL fuera de una petición. Se encontró que una observación desactivada (la tarea programada) seguía actuando como "padre", y el filtro lo tiene en cuenta.
  - Métricas: `loan.outbox.pending`, `loan.outbox.published`, `loan.outbox.failed` y `loan.outbox.lag`, con una fila nueva en el dashboard.
- **Docker y CI:**
  - Servicio `rabbitmq` (perfil `rabbitmq`, consola en :15672, volumen `rabbitmq-data`).
  - El E2E del CI corre `postgres` con Kafka, `mysql` con RabbitMQ y `memory` sin broker.
  - Dependabot ignora las versiones mayores de PostgreSQL y MySQL, porque cambian el formato de los datos del volumen.
- **Pruebas nuevas** (478 en total):
  - `OutboxServicesTest`: orden, broker caído y recuperación, parada en el primer fallo, lotes y purga.
  - `OutboxPortContractTest`: memoria, PostgreSQL y MySQL con Testcontainers, lo que prueba también `SKIP LOCKED` en los dos motores.
  - `MessageBrokerPortContractTest`: Kafka y RabbitMQ reales con Testcontainers.
  - `LoanApplicationOutboxListenerTest` y `BackgroundNoiseObservationConfigTest`.
- **Demo medida:**
  - Con Kafka detenido, el flujo aprobado respondió 13/13 y 7 eventos quedaron pendientes.
  - Al encender Kafka salieron en segundos (14 s en el outbox) y llegaron las notificaciones que faltaban.
  - Lo mismo con RabbitMQ.
- **Decisión documentada:** la evaluación de riesgo sigue llamando a la central dentro de la transacción. Separarla obligaría a partir el caso de uso en dos transacciones y a perder la atomicidad del cambio de estado con su seguimiento y su evento. El costo está acotado por los timeouts (peor caso 3,6 s) y el circuit breaker (10 ms cuando la central está caída).

**Cierre: versión 1.2.0**

- `pom.xml` en `1.2.0`. Fusión en `develop` y `main`, y tag `v1.2.0`.

### Mantenimiento — Spring Boot 4.2.1 (rama `chore/spring-boot-4.2`)

- Dependabot propuso en un solo PR Spring Boot 4.1.4 → **4.2.1**, springdoc 3.3.0, el appender de OpenTelemetry 2.34.0-alpha, lz4-java 1.16.0, JaCoCo 0.8.16 y Maven 3.10.3. El PR no compilaba.
- **Causa:** en Spring Boot 4.2, `spring-boot-starter-amqp` pasó a ser un cliente genérico de AMQP 1.0 y RabbitMQ quedó en su propio módulo. Dependabot solo cambia versiones, no código, así que el PR se cerró y la actualización se hizo a mano:
  - `spring-boot-starter-amqp` → `spring-boot-starter-rabbitmq`.
  - `org.springframework.boot.amqp.*` → `org.springframework.boot.rabbitmq.*` (indicador de salud y exclusión de la autoconfiguración en el perfil `memory`).
- Antes, desde Dependabot: Kafka 3.9 → **4.3.1** (sin cambios: el proyecto ya usaba KRaft) y Grafana otel-lgtm 0.44.0.
- Se hizo antes de la fase 12 para construir la seguridad sobre la versión nueva y probarla una sola vez.

### 12 — Seguridad OAuth2 con dos proveedores de identidad

**Objetivo:** proteger la API sin que el dominio ni los casos de uso sepan de tokens, y demostrar que el proveedor de identidad es un detalle intercambiable, como la base de datos o el broker.

- **La API es un resource server OAuth2** (`spring-boot-starter-security-oauth2-resource-server`). No guarda usuarios ni contraseñas: valida tokens JWT. Todo está en `shared/infrastructure/security`:
  - `MultiIssuerAuthenticationConfig`: un validador por emisor (`JwtIssuerAuthenticationManagerResolver`). Verifica la firma con el JWKS del proveedor (descargado una vez y en caché), la expiración, el emisor exacto y la audiencia `loan-origination-api`. Un emisor desconocido se rechaza sin descargar nada.
  - `ProviderJwtAuthenticationConverter`: traduce los roles de cada proveedor (`realm_access.roles` en Keycloak, `roles` en Spring Authorization Server) a `ROLE_*` e ignora los que no son de la API.
  - `SecurityConfig`: sin sesión ni CSRF (API stateless con Bearer), matriz de permisos en un solo lugar y `denyAll` para cualquier ruta que no esté en ella.
  - `SecurityErrorHandlers`: 401 y 403 con el `ErrorResponse` de la API (incluido el `traceId`) y el header `WWW-Authenticate` del estándar.
  - Los proveedores se configuran con propiedades (`app.security.providers.<nombre>.issuer`, `jwk-set-uri`, `roles-claim`, `username-claim`). El emisor es la dirección pública (`localhost`) y las claves se leen por la red interna de Docker.
- **Dos proveedores:**
  - **Keycloak 26.8**: el realm `loan-origination` (roles, clientes y el mapper de audiencia) se importa al arrancar desde `identity/keycloak/loan-origination-realm.json`. Los secretos llegan por variable de entorno (`${IDP_CLIENT_SECRET}` dentro del JSON).
  - **Spring Authorization Server**: módulo `auth-server/` con su propio `pom.xml`, `Dockerfile` y pruebas. Los clientes se registran por propiedades de Spring Boot; un `OAuth2TokenCustomizer` agrega la audiencia y los roles.
  - En los dos, cuatro clientes de demostración (`demo-customer`, `demo-analyst`, `demo-committee`, `demo-admin`) piden tokens con `client_credentials`. Spring Authorization Server no permite que dos clientes compartan secreto, así que cada uno usa el secreto base más su nombre.
- **El actor sale del token.** `decidedBy` y `disbursedBy` se quitaron de los cuerpos de las peticiones: los toma el adaptador REST del usuario autenticado (`CurrentUser`). Antes cualquiera podía escribir otro nombre.
- **RN-07b en el dominio.** Nueva regla: el analista decide lo que está en estudio y el comité lo que está en comité. `LoanApplication.approve/reject` reciben un `Decider` (id y atribuciones `ANALYST`/`COMMITTEE`). El adaptador traduce los roles a atribuciones y el dominio decide; si no alcanzan, `InsufficientAuthorityException` → 403 con `code: RN-07b`. La configuración de Spring solo dice quién puede llamar a la ruta.
- **Bruno:** carpeta `00-autenticacion` (un token por rol) y `05-seguridad` (401 sin token, 403 por rol, 401 con token alterado). Cada petición usa el token de su rol. `TOKEN_URL` elige el proveedor y el secreto se lee de la variable de entorno `IDP_CLIENT_SECRET`.
- **Docker y CI:**
  - Servicios `keycloak` (puerto 8180, healthcheck a `/health/ready` con bash puro porque la imagen no trae curl) y `auth-server` (puerto 9000).
  - El E2E prueba tres combinaciones: PostgreSQL + Kafka + Keycloak, MySQL + RabbitMQ + Spring Authorization Server y memoria + Spring Authorization Server. El job de build también prueba `auth-server`, y Dependabot vigila los dos `pom.xml`.
- **Pruebas nuevas** (518 en total, más 4 de `auth-server`):
  - `SecurityApiTest`: dos proveedores de prueba firman tokens reales con claves RSA distintas y WireMock publica sus JWKS. Prueba tokens de los dos a la vez, emisor desconocido, firma falsificada, expiración, audiencia, rutas públicas, 401/403 en el formato de la API, la matriz de permisos completa (cada ruta con cada rol) y RN-07b de punta a punta con el cliente de un proveedor y el analista y el comité del otro.
  - `ProviderJwtAuthenticationConverterTest`, reglas RN-07b en `LoanApplicationTest` y `AuthServerApplicationTest` (el contrato del token de Spring Authorization Server con la API).
- **Verificación en vivo:** la colección (48 peticiones, 62 aserciones) pasó completa con tokens de Keycloak y luego de Spring Authorization Server contra la misma instancia de la API, y en las tres combinaciones del CI. Las decisiones quedaron registradas con el usuario del token (`service-account-demo-analyst` o `demo-analyst`).
- **Decisión documentada:** los clientes de demostración usan `client_credentials` (máquina a máquina). El flujo de personas (*authorization code + PKCE* desde un frontend) queda fuera porque el proyecto no tiene frontend; la API no cambiaría, porque solo valida tokens. Tampoco se vincula todavía el cliente autenticado con su registro de `Customer` (un cliente podría consultar otra solicitud si conoce su id, un UUID no adivinable); es el siguiente paso natural.

**Cierre: versión 1.3.0**

- `pom.xml` en `1.3.0` (la API y `auth-server`). Fusión en `develop` y `main`, y tag `v1.3.0`.
- El pipeline del tag pasó completo: el release `v1.3.0` tiene el jar adjunto y GHCR publica la imagen como `1.3.0`, `1.3` y `latest`.

### Ajustes de pruebas según la rúbrica (rama `test/webmvc-archunit`, PR #9)

Dos puntos que la rúbrica nombra de forma explícita en Testing y que faltaban tal cual:

- **`@WebMvcTest` del adaptador REST** (`LoanApplicationControllerWebMvcTest`, 10 pruebas): Spring levanta solo la capa web (controlador, validación, `GlobalExceptionHandler`, JSON y seguridad) y los casos de uso son dobles de Mockito. Verifica que el adaptador traduce bien en las dos direcciones: el cuerpo y la URL se convierten en el comando correcto, quién decide y quién desembolsa salen del token aunque el cuerpo diga otra cosa, un DTO inválido o un id que no es UUID dan 400 sin llamar al caso de uso, las excepciones se vuelven 404 y 422 con su código de regla, y sin token o con un rol sin permiso la petición no llega al controlador.
- **Los adaptadores no se llaman entre sí** (4 reglas nuevas de ArchUnit, 17 en total): un adaptador de entrada no usa uno de salida ni al revés, y los de la misma dirección son independientes entre sí.
  - La regla encontró un caso real: el listener que guarda los eventos en el outbox (`in/event`) usaba el mensaje de integración y su mapper, que estaban en `out/messaging` aunque ahí no había ningún adaptador de salida. Se movieron a `in/event`, junto al listener que los usa, igual que los DTO REST viven junto a su controlador.
- Resultado: 532 pruebas, 0 fallas, cobertura de domain y application en 94,5 %.
- En el CI, la rama `test/**` no dispara el pipeline por push: se probó con el pull request #9 hacia `develop`. Después del merge, la construcción de la imagen falló una vez por un problema de red del runner y pasó al volver a ejecutarla.

**Presentación y README**

- La presentación pasa a 31 diapositivas: carpetas reales del módulo `loanapplication`, recorrido real de la evaluación de riesgo (10 pasos), vista de alto nivel de los componentes, Docker en tu equipo, en el CI y en GHCR, y el pipeline de CI/CD como esquema.
- El README suma la vista de alto nivel en Mermaid, con los 8 flujos explicados.

**Cierre: versión 1.3.1**

- Versión de mantenimiento, sin cambios de funcionalidad: `pom.xml` en `1.3.1` (la API y `auth-server`). Fusión de `develop` en `main` y tag `v1.3.1`.
