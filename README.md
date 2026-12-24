<div align="center">

# 🏦 Loan Origination System

**Sistema de originación de créditos con Arquitectura Hexagonal (Puertos y Adaptadores)**

Gestiona la solicitud de crédito desde la radicación hasta el desembolso: requisitos, pago del estudio, evaluación de riesgo, observaciones y subsanación, decisión del analista o del comité, plan de pagos y encuesta de satisfacción. La API está protegida con OAuth2 y acepta tokens de dos proveedores de identidad a la vez.

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.10.3-C71A36?logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-6-25A162?logo=junit5&logoColor=white)
![ArchUnit](https://img.shields.io/badge/ArchUnit-1.5.1-blue)
[![CI/CD](https://github.com/JairoCastanedaP/loan-origination-system/actions/workflows/ci.yml/badge.svg)](https://github.com/JairoCastanedaP/loan-origination-system/actions/workflows/ci.yml)
[![CodeQL](https://github.com/JairoCastanedaP/loan-origination-system/actions/workflows/codeql.yml/badge.svg)](https://github.com/JairoCastanedaP/loan-origination-system/actions/workflows/codeql.yml)
![Pruebas](https://img.shields.io/badge/pruebas-532%20pasando-brightgreen)
![Cobertura](https://img.shields.io/badge/cobertura%20domain%2Bapplication-94%25-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)
![Kafka](https://img.shields.io/badge/Kafka-4.3-231F20?logo=apachekafka&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-4.4-FF6600?logo=rabbitmq&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-OAuth2%20%C2%B7%20JWT-6DB33F?logo=springsecurity&logoColor=white)
![Keycloak](https://img.shields.io/badge/Keycloak-26.8-4D4D4D?logo=keycloak&logoColor=white)
![OpenAPI](https://img.shields.io/badge/OpenAPI-Swagger%20UI-85EA2D?logo=swagger&logoColor=black)
![OpenTelemetry](https://img.shields.io/badge/OpenTelemetry-OTLP-000000?logo=opentelemetry&logoColor=white)
![Grafana](https://img.shields.io/badge/Grafana-Tempo%20%C2%B7%20Loki%20%C2%B7%20Prometheus-F46800?logo=grafana&logoColor=white)
[![Release](https://img.shields.io/github/v/release/JairoCastanedaP/loan-origination-system?label=versi%C3%B3n)](https://github.com/JairoCastanedaP/loan-origination-system/releases)

</div>

---

Proyecto final del curso **Hexagonal Architecture with Java & Spring** (Galaxy Training, CURS-000631). La aplicación crece de adentro hacia afuera: primero el dominio y los casos de uso, que no dependen de ningún framework, y después los adaptadores que los conectan con el exterior.

## 📊 Avance

| Fase | Rama | Contenido | Estado |
|---|---|---|---|
| 00 | `architecture/00-project-foundation` | Proyecto base, requerimientos y roadmap | ✅ |
| 01 | `architecture/01-domain-foundation` | `AggregateRoot`, eventos, validaciones, excepciones y VOs compartidos | ✅ |
| 02 | `architecture/02-credit-domain` | Producto, cliente y solicitud de crédito con estados, política de crédito y plan de pagos | ✅ |
| 02b | `architecture/02b-feature-packages` | Paquetes por módulo de negocio | ✅ |
| 03 | `architecture/03-domain-testing` | Pruebas del dominio, casos límite y reglas de arquitectura (ArchUnit) | ✅ |
| 04a | `architecture/04a-use-cases-intake` | Encuesta y casos de uso de radicación | ✅ |
| 04b | `architecture/04b-use-cases-review` | Casos de uso de estudio, decisión, desembolso, vencimiento y consultas | ✅ |
| 05 | `architecture/05-rest-adapter` | API REST v1, DTOs, manejo de errores y Swagger | ✅ |
| 06 | `architecture/06-persistence-adapters` | PostgreSQL (JPA), seguimiento de estados y estadísticas | ✅ |
| 07 | `architecture/07-integrations` | Eventos a Kafka, notificaciones y job de vencimiento | ✅ |
| 08 | `architecture/08-rubric-alignment` | Rúbrica: transacciones con decorador, consumidor idempotente, contract test con Testcontainers, JaCoCo, Actuator, CI y MySQL como segunda base | ✅ |
| 09 | `architecture/09-integrations-packaging` | Imagen Docker de la app, CI/CD con publicación en GHCR, central de riesgo REST con Resilience4j y release **v1.0.0** | ✅ |
| 10 | `architecture/10-observability` | Observabilidad con OpenTelemetry: trazas distribuidas (HTTP, SQL, central de riesgo y Kafka), métricas de negocio y RED, logs JSON correlacionados y Grafana con dashboard como código. Release **v1.1.0** | ✅ |
| 11 | `architecture/11-outbox-rabbitmq` | Patrón **Transactional Outbox** (los eventos no se pierden si el broker cae) y **RabbitMQ** como broker intercambiable con Kafka. Release **v1.2.0** | ✅ |
| 12 | `architecture/12-security` | **Seguridad OAuth2**: la API valida JWT de **Keycloak** y de **Spring Authorization Server** a la vez, con roles por endpoint y la regla de atribución del comité en el dominio. Release **v1.3.0** | ✅ |

El detalle de cada fase está en el [roadmap](docs/02-roadmap.md). La carga y exportación en CSV (RF-23 y RF-24, prioridad *Could*) quedan para una versión posterior.

## 🔄 Flujo del crédito

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> SUBMITTED: radicar
    DRAFT --> CANCELLED: cancelar
    SUBMITTED --> UNDER_REVIEW: pagar estudio
    SUBMITTED --> CANCELLED: cancelar
    UNDER_REVIEW --> OBSERVED: observar
    OBSERVED --> REMEDIATED: subsanar
    OBSERVED --> EXPIRED: plazo vencido
    REMEDIATED --> UNDER_REVIEW: reanudar estudio
    UNDER_REVIEW --> IN_COMMITTEE: monto > 50M
    UNDER_REVIEW --> APPROVED: aprobar
    UNDER_REVIEW --> REJECTED: negar
    IN_COMMITTEE --> APPROVED: aprobar
    IN_COMMITTEE --> REJECTED: negar
    APPROVED --> DISBURSED: desembolsar
    REJECTED --> [*]
    DISBURSED --> [*]
    EXPIRED --> [*]
    CANCELLED --> [*]
```

1. El cliente crea la solicitud con producto, monto y plazo, carga los requisitos y la radica.
2. Con el pago del estudio confirmado, la solicitud pasa a estudio.
3. El sistema consulta el score, calcula la cuota y la capacidad de pago y emite una **recomendación automática** (`APPROVE` o `REJECT`, con sus motivos).
4. El analista puede observar la solicitud. El cliente tiene 5 días para subsanar; si no lo hace, la solicitud vence.
5. **La decisión final siempre es humana.** La toma el analista, o el comité si el monto supera 50.000.000 COP. Si se aparta de la recomendación, debe justificarla.
6. Al aprobar se genera el plan de pagos. Después se registra el desembolso y el cliente responde la encuesta.

<details>
<summary><b>📏 Reglas de negocio principales</b></summary>

| ID | Regla |
|---|---|
| RN-01 | Monto y plazo dentro de los límites del producto |
| RN-02 | Solo se radica con todos los requisitos obligatorios del producto |
| RN-03 | La solicitud pasa a estudio solo con el pago exacto de la tarifa de estudio |
| RN-04 | Cuota fija con amortización francesa, usando la tasa mensual equivalente a la efectiva anual |
| RN-05 | La cuota no puede superar el 40% del ingreso mensual |
| RN-06 | Recomendación `APPROVE` solo con score ≥ 500 y RN-05 cumplida |
| RN-07 | Los montos mayores a 50.000.000 COP los decide el comité |
| RN-08 | 5 días calendario para subsanar una observación |
| RN-09 / RN-09a | Negar exige motivo; apartarse de la recomendación exige justificación |
| RN-11 | El cliente solo puede cancelar antes de que la solicitud entre a estudio |
| RN-12 | Una sola solicitud abierta por cliente y producto |
| RN-13 | Una encuesta por solicitud cerrada, con calificación de 1 a 5 |

Los umbrales de RN-05 a RN-08 están reunidos en `CreditPolicy` para que sean configurables. La lista completa está en el [análisis de requerimientos](docs/01-analisis-de-requerimientos.md).

</details>

## 🧱 Arquitectura

### Vista de alto nivel: cómo se comunican los componentes

```mermaid
flowchart LR
    U["Usuarios<br/>cliente · analista · comité · admin<br/>(Bruno, Swagger UI o un frontend)"]
    subgraph IDPS["Proveedores de identidad"]
        KC["Keycloak<br/>:8180"]
        SAS["Spring Authorization Server<br/>:9000"]
    end
    subgraph API["loan-origination-system · Spring Boot · :8085"]
        REST["REST API v1<br/>resource server OAuth2"]
        JOBX["Job de vencimiento"]
        CONS["Consumidor de notificaciones<br/>idempotente"]
        CORE{{"Casos de uso + dominio"}}
        JPA["Adaptador JPA"]
        RC["Cliente REST<br/>Retry + circuit breaker"]
        RELAYX["Outbox + relay"]
        OTEL["OpenTelemetry"]
        REST --> CORE
        JOBX --> CORE
        CONS --> CORE
        CORE --> JPA
        CORE --> RC
        CORE --> RELAYX
    end
    DB[("PostgreSQL o MySQL<br/>datos + tabla outbox")]
    BUREAU["Central de riesgo<br/>API REST (WireMock :8089)"]
    BROKER[["Kafka o RabbitMQ<br/>loan-application-events · DLT/DLQ"]]
    GRAF["Grafana LGTM<br/>Prometheus · Tempo · Loki · :3000"]

    U -- "1 · pide un token" --> IDPS
    U -- "2 · HTTPS + Bearer JWT" --> REST
    IDPS -. "3 · claves públicas (JWKS)" .-> REST
    JPA -- "4 · SQL, una transacción" --> DB
    RC -- "5 · GET /scores/{doc}" --> BUREAU
    RELAYX -- "6 · publica" --> BROKER
    BROKER -. "7 · consume (asíncrono)" .-> CONS
    OTEL -- "8 · OTLP" --> GRAF
```

1. El usuario pide un token a uno de los dos proveedores de identidad.
2. Llama a la API con ese token.
3. La API no consulta al proveedor en cada petición: descarga una vez sus claves públicas y verifica la firma.
4. El adaptador JPA guarda el cambio de estado y el evento en la tabla outbox, en la misma transacción.
5. El cliente REST consulta el score en la central de riesgo.
6. El relay publica los eventos del outbox en Kafka o RabbitMQ.
7. El consumidor de la misma aplicación los recibe y registra las notificaciones sin repetirlas.
8. Las trazas, métricas y logs salen por OTLP hacia Grafana.

Cada dependencia externa está detrás de un puerto: cambiar la base, el broker, la central o el proveedor de identidad es cambiar de adaptador o de configuración.

### Dentro del hexágono

```mermaid
flowchart LR
    IDP["Keycloak · Spring Authorization Server<br/>tokens JWT"]
    subgraph IN["Adaptadores de entrada"]
        REST["REST + Swagger<br/>resource server OAuth2"]
        JOB["Job de vencimiento"]
        KIN["Consumidor Kafka o RabbitMQ<br/>notificaciones"]
        RELAY["Relay del outbox"]
    end
    subgraph APP["Aplicación"]
        PIN(["Puertos de entrada<br/>UseCase + Command/Query"])
        SVC["Servicios"]
        POUT(["Puertos de salida<br/>CommandPort / QueryPort"])
    end
    subgraph DOM["Dominio: Java puro"]
        AGG["LoanApplication · CreditProduct<br/>Customer · Survey"]
        POL["CreditPolicy · AmortizationCalculator"]
    end
    subgraph OUT["Adaptadores de salida"]
        SQL[("PostgreSQL")]
        RISK["Central de riesgo<br/>REST + Resilience4j"]
        OUTBOX[("Outbox<br/>misma base")]
        MQ["Kafka o RabbitMQ"]
    end
    IDP -. "firma (JWKS)" .-> REST
    REST --> PIN
    JOB --> PIN
    RELAY --> PIN
    MQ -.-> KIN
    PIN --> SVC
    SVC --> DOM
    SVC --> POUT
    POUT -.-> SQL
    POUT -.-> RISK
    POUT -.-> OUTBOX
    POUT -.-> MQ
```

- **Dominio:** agregados con `create`/`reconstitute`, Value Objects inmutables con `of(...)`, estados con `transitionTo(...)` y eventos de dominio como `record`. No importa nada fuera de `java.*`.
- **Aplicación:**
  - Un puerto de entrada por caso de uso, con su `Command` o `Query`.
  - Los puertos de salida separan escritura y lectura: `XxxCommandPort` trabaja con el agregado y `XxxQueryPort` devuelve vistas.
  - Los servicios no tienen anotaciones de Spring y reciben un `Clock` para no depender de la hora del sistema.
- **Infraestructura:** adaptadores y configuración de Spring (`XxxConfig` con `@Bean`). Es la única capa que conoce frameworks.

<details>
<summary><b>🛡️ Reglas de arquitectura verificadas con ArchUnit</b></summary>

`HexagonalArchitectureTest` hace fallar el build si:

- Una capa depende de otra en sentido contrario (infraestructura → aplicación → dominio).
- El dominio usa algo distinto de `java.*` y del propio dominio.
- La aplicación usa Spring, Jakarta, Hibernate o Lombok.
- `shared` depende de un módulo de negocio, o un módulo usa los adaptadores o los servicios de otro.
- Un adaptador usa a otro: uno de entrada a uno de salida (o al revés), o dos de la misma dirección entre sí (REST y mensajería, persistencia y central de riesgo). Cada adaptador habla solo con un puerto.
- Los eventos no son `record` que implementan `DomainEvent`, o los puertos no son interfaces.

</details>

## 🧩 Casos de uso

<details>
<summary><b>Ver los 25 casos de uso por módulo</b></summary>

| Módulo | Casos de uso |
|---|---|
| customer | Registrar cliente (documento único), consultar por id y por documento |
| creditproduct | Crear producto, consultar producto |
| loanapplication | Crear solicitud (RN-12 y número `LOS-AAAA-NNNNNN`), cargar requisito, radicar, registrar pago |
| loanapplication | Evaluar riesgo, observar, subsanar, reanudar estudio, escalar al comité, aprobar, negar |
| loanapplication | Desembolsar, cancelar, vencer solicitudes sin subsanar, consultar solicitud y plan de pagos |
| loanapplication | Registrar y consultar el seguimiento de estados (RF-19) |
| survey | Responder la encuesta |
| statistics | Consultar estadísticas (RF-22) |

</details>

## 📁 Estructura

```text
src/main/java/com/co/bank/credit/loan_origination_system/
├── loanapplication/   Solicitud de crédito (módulo central)
│   ├── domain/            LoanApplication, estados, CreditPolicy, eventos, amortización
│   ├── application/       port/in, port/out, service
│   └── infrastructure/    config, in/rest, in/event (listeners y contrato del mensaje), in/scheduler,
│                          out/persistence (jpa y memoria), out/riskbureau, out/metrics
├── customer/          Cliente
├── creditproduct/     Producto de crédito
├── survey/            Encuesta de satisfacción
├── statistics/        Estadísticas (RF-22)
├── notification/      Notificaciones al cliente desde Kafka o RabbitMQ (RF-20), idempotentes
└── shared/            AggregateRoot, DomainEvent, VOs, excepciones y puertos comunes;
                       outbox (puertos, servicios y relay); en infrastructure: web, transacciones,
                       observabilidad y los adaptadores de Kafka y RabbitMQ
observability/grafana/  Dashboard de Grafana y su provisioning, como código
risk-bureau-stub/       Stubs de WireMock de la central de riesgo
```

Cada módulo se divide en `domain`, `application` e `infrastructure`. Las pruebas replican la misma estructura en `src/test/java`.

## 🛠️ Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 25 |
| Framework | Spring Boot 4.2.1 |
| Build | Maven 3.10.3 (wrapper incluido) |
| API | Spring Web MVC, Jakarta Validation, springdoc-openapi 3.3.0 (Swagger UI) |
| Seguridad | Spring Security 7 (OAuth2 resource server, JWT), Keycloak 26.8 y Spring Authorization Server |
| Pruebas | JUnit 6, AssertJ, Mockito, MockMvc, Spring Security Test, WireMock, Testcontainers, ArchUnit 1.5.1, JaCoCo 0.8.16 |
| Observabilidad | OpenTelemetry (OTLP), Micrometer (métricas y tracing), datasource-micrometer (SQL), Spring Boot Actuator y logs estructurados ECS; Grafana, Prometheus, Tempo y Loki (`grafana/otel-lgtm`) |
| CI/CD y seguridad | GitHub Actions, GitHub Container Registry, Trivy, CodeQL, Dependabot, Bruno CLI |
| Persistencia | Spring Data JPA, Hibernate, PostgreSQL 16 o MySQL 8.4 (por perfil) |
| Mensajería | Transactional Outbox; Spring for Apache Kafka, Kafka 4.3 (KRaft) y Kafka UI; Spring for RabbitMQ y RabbitMQ 4.4 (con consola de administración) |
| Contenedores | Docker (imagen multi-stage de la API) y Docker Compose |

## ▶️ Cómo ejecutar

Requisitos: JDK 25 y Docker.

**1. Configurar las credenciales.** Copia la plantilla y cambia las claves (`DB_PASSWORD`, `IDP_CLIENT_SECRET` y `KEYCLOAK_ADMIN_PASSWORD`). El archivo `.env` no se versiona.

```bash
cp .env.example .env
```

**2. Levantar PostgreSQL, Kafka, Kafka UI, la central de riesgo simulada y los dos proveedores de identidad** (puertos 5434, 9092, 7086, 8089, 8180 para Keycloak y 9000 para Spring Authorization Server). La primera vez se construye la imagen de `auth-server`:

```bash
docker compose up -d
```

**3. Arrancar la API** (en el puerto 8085):

```bash
./mvnw spring-boot:run
```

La documentación interactiva queda en [`http://localhost:8085/swagger-ui.html`](http://localhost:8085/swagger-ui.html). Todas las rutas de negocio piden un token: se obtiene como se explica en [Seguridad](#-seguridad-oauth2-con-dos-proveedores-de-identidad) y se pega en el botón **Authorize**. Al arrancar se crean dos productos de ejemplo:

| Producto | Id |
|---|---|
| Libre inversión (24% E.A., 1M a 100M, 12 a 60 meses) | `11111111-1111-4111-8111-111111111111` |
| Vehículo (19,5% E.A., 5M a 150M, 12 a 72 meses) | `22222222-2222-4222-8222-222222222222` |

**Alternativa: todo en contenedores.** La API también corre como contenedor; un solo comando levanta la API, PostgreSQL y Kafka (la imagen se construye la primera vez):

```bash
docker compose --profile app up -d
```

El perfil se elige al arrancar, sin reconstruir la imagen (`postgres` por defecto):

```bash
APP_PROFILE=memory docker compose --profile app up -d app
```

```bash
APP_PROFILE=mysql docker compose --profile app --profile mysql up -d
```

También se puede fijar en `.env` con `APP_PROFILE=...`. Antes de usar el contenedor, detén la API que corre con `./mvnw`, porque las dos usan el puerto 8085 (o cambia `APP_PORT`).

En [Kafka UI](http://localhost:7086) se ven los mensajes del tópico `loan-application-events`: cada cambio de la solicitud se publica ahí, y el consumidor de notificaciones escribe en el log el aviso al cliente (RF-20). El job de vencimiento (RF-13) corre cada hora.

La central de riesgo está simulada: el score son los tres últimos dígitos del documento. Por ejemplo, CC `1020304750` da 750 y CC `1020304450` da 450, que recibe recomendación de negar. Hay dos adaptadores, que se eligen con `RISK_BUREAU_MODE`:

| Modo | Adaptador | Cuándo |
|---|---|---|
| `simulated` | En proceso, sin red | Por defecto con `./mvnw` |
| `rest` | `GET /scores/{documento}` contra el contenedor `risk-bureau` (WireMock, [`risk-bureau-stub/`](risk-bureau-stub)), con timeouts, reintentos y circuit breaker de **Resilience4j** | Por defecto en la API en contenedor; con `./mvnw`: `RISK_BUREAU_MODE=rest ./mvnw spring-boot:run` |

<details>
<summary><b>🛡️ Probar la resiliencia de la central de riesgo</b></summary>

Con la API en modo `rest`:

1. Consultar la central directamente: `curl localhost:8089/scores/1020304750` → `{"score": 750, ...}`.
2. Apagarla: `docker compose stop risk-bureau`.
3. Evaluar el riesgo de una solicitud: la API reintenta 3 veces (200 ms y 400 ms de espera) y responde **503** con `code: RISK_BUREAU_UNAVAILABLE`. La solicitud sigue en estudio.
4. Repetir: con el 50 % de fallos en los últimos intentos, el **circuit breaker** se abre y la API responde 503 de inmediato, sin llamar a la central. Se ve en `/actuator/health` (`circuitBreakers.riskBureau: CIRCUIT_OPEN`) y en `/actuator/circuitbreakers`.
5. Encenderla: `docker compose start risk-bureau`. A los 30 s el circuito deja pasar llamadas de prueba y, si funcionan, se cierra.

</details>

**Colección de peticiones.** La carpeta [`api-requests/`](api-requests) tiene el flujo listo para ejecutar con [Bruno](https://www.usebruno.com), un cliente de APIs de código abierto. En Bruno: *Open Collection* → elegir la carpeta `api-requests`. Las peticiones de cada carpeta se ejecutan en orden y guardan solas los ids y los tokens que necesitan las siguientes. Cada petición tiene aserciones (código HTTP esperado y, en las clave, la recomendación o la regla de negocio), así que la colección también sirve como prueba de punta a punta: el pipeline la ejecuta con la CLI de Bruno.

El secreto de los clientes de demostración se lee de la variable de entorno `IDP_CLIENT_SECRET` (o de un archivo `api-requests/.env`, que no se versiona). Con tokens de Keycloak:

```bash
cd api-requests && IDP_CLIENT_SECRET=tu-secreto npx @usebruno/cli run -r
```

Con tokens de Spring Authorization Server, la misma colección contra la misma API:

```bash
cd api-requests && IDP_CLIENT_SECRET=tu-secreto npx @usebruno/cli run -r --env-var TOKEN_URL=http://localhost:9000/oauth2/token
```

| Carpeta | Qué muestra |
|---|---|
| `00-autenticacion` | Un token por rol (cliente, analista, comité y administrador) con `client_credentials` |
| `01-flujo-aprobado` | De registrar el cliente hasta el desembolso, el seguimiento y la encuesta |
| `02-observacion-y-negacion` | Requisitos faltantes (RN-02), score bajo, observación y subsanación, RN-09a y negación |
| `03-consultas` | Productos, cliente por documento, estadísticas y vencimiento manual |
| `04-errores` | Respuestas 400, 404, 409 y 422 |
| `05-seguridad` | Sin token (401), rol insuficiente (403) y token alterado (401) |

**Pruebas** (no necesitan base de datos):

```bash
./mvnw clean verify
```

Ejecuta las 532 pruebas (más las 4 de `auth-server`: `./mvnw -f auth-server/pom.xml verify`) y verifica que la cobertura de domain y application sea de al menos 70 % (hoy 94 %). El contract test con PostgreSQL y MySQL usa Testcontainers, así que Docker debe estar encendido. Reportes: [`docs/reports/test-report.md`](docs/reports/test-report.md) y [`docs/reports/coverage/index.html`](docs/reports/coverage/index.html).

<details>
<summary><b>Otras opciones</b></summary>

- Con los datos en memoria y sin Kafka: `docker compose up -d auth-server` (para tener un proveedor de identidad) y `./mvnw spring-boot:run -Dspring-boot.run.profiles=memory`
- Con PostgreSQL pero sin broker de mensajería: `MESSAGING_BROKER=none ./mvnw spring-boot:run`
- Con RabbitMQ en lugar de Kafka: `docker compose --profile rabbitmq up -d` y `MESSAGING_BROKER=rabbitmq ./mvnw spring-boot:run` (consola en [localhost:15672](http://localhost:15672))
- Con MySQL en lugar de PostgreSQL (puerto 3307): `docker compose --profile mysql up -d` y luego `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql`
- Otro puerto: `SERVER_PORT=9090 ./mvnw spring-boot:run`
- Empezar con la base de datos vacía: `docker compose down -v` y luego `docker compose up -d`
- Construir solo la imagen: `docker build -t loan-origination-system .`

</details>

<details>
<summary><b>🌐 Endpoints de la API v1</b></summary>

| Método | Ruta | Acción |
|---|---|---|
| POST | `/api/v1/customers` | Registrar cliente |
| GET | `/api/v1/customers/{id}` | Consultar cliente |
| GET | `/api/v1/customers?documentType=CC&documentNumber=…` | Consultar cliente por documento |
| POST | `/api/v1/credit-products` | Crear producto |
| GET | `/api/v1/credit-products/{id}` | Consultar producto |
| POST | `/api/v1/loan-applications` | Crear solicitud |
| GET | `/api/v1/loan-applications/{id}` | Consultar solicitud |
| GET | `/api/v1/loan-applications/{id}/payment-plan` | Consultar plan de pagos |
| GET | `/api/v1/loan-applications/{id}/status-history` | Consultar seguimiento de estados (RF-19) |
| POST | `/api/v1/loan-applications/{id}/requirements` | Cargar requisito |
| POST | `/api/v1/loan-applications/{id}/submission` | Radicar |
| POST | `/api/v1/loan-applications/{id}/study-fee-payment` | Registrar pago del estudio |
| POST | `/api/v1/loan-applications/{id}/risk-assessment` | Evaluar riesgo |
| POST | `/api/v1/loan-applications/{id}/observations` | Observar |
| POST | `/api/v1/loan-applications/{id}/remediation` | Subsanar |
| POST | `/api/v1/loan-applications/{id}/review-resumption` | Reanudar estudio |
| POST | `/api/v1/loan-applications/{id}/committee-escalation` | Escalar al comité |
| POST | `/api/v1/loan-applications/{id}/approval` | Aprobar |
| POST | `/api/v1/loan-applications/{id}/rejection` | Negar |
| POST | `/api/v1/loan-applications/{id}/disbursement` | Desembolsar |
| POST | `/api/v1/loan-applications/{id}/cancellation` | Cancelar |
| POST | `/api/v1/loan-applications/expirations` | Vencer solicitudes sin subsanar |
| POST | `/api/v1/surveys` | Responder encuesta |
| GET | `/api/v1/loan-applications/{id}/notifications` | Notificaciones enviadas al cliente (RF-20) |
| GET | `/api/v1/statistics` | Consultar estadísticas (RF-22) |

Errores: 400 datos inválidos, 401 sin token o token inválido, 403 rol sin permiso o atribución insuficiente (`code: RN-07b`), 404 no encontrado, 405 método no permitido, 409 duplicado, 422 regla de negocio incumplida (con el código de la regla en `code`) y 503 servicio externo no disponible (`RISK_BUREAU_UNAVAILABLE`). Cada error trae el `traceId` de la petición, y todas las respuestas lo devuelven en el header `X-Trace-Id`.

Monitoreo (Actuator): `GET /actuator/health` (app, base de datos, RabbitMQ cuando es el broker y el circuit breaker de la central), `/livez` y `/readyz` (probes de Kubernetes), `/actuator/info`, `/actuator/metrics`, `/actuator/circuitbreakers` y `/actuator/retries`.

**Destinos de mensajería**

| Broker | Destino | Contenido |
|---|---|---|
| Kafka | tópico `loan-application-events` | Cada evento de la solicitud (`LoanApplicationEventMessage` en JSON, clave = id de la solicitud) |
| Kafka | tópico `loan-application-events.DLT` | Mensajes que el consumidor no pudo procesar después de 2 reintentos |
| RabbitMQ | exchange topic `loan-application-events` → cola `loan-origination.notifications` | Los mismos mensajes, con routing key = tipo de evento (`loan-application.approved`…) |
| RabbitMQ | cola `loan-origination.notifications.dlq` | Mensajes que el consumidor no pudo procesar después de 3 intentos |

</details>

## 📬 Mensajería confiable: Transactional Outbox

**El problema (lo mostraron las trazas de la v1.1.0):** el evento se enviaba a Kafka *durante* la transacción, antes del commit. Son dos escrituras en dos sistemas distintos:
- si Kafka estaba caído, la solicitud cambiaba de estado y el evento se perdía;
- si la transacción fallaba después del envío, el evento anunciaba algo que nunca pasó.

**La solución:** el evento se guarda como una fila más en la tabla `outbox_messages`, **en la misma transacción** que el cambio de negocio. Un proceso aparte (el *relay*) la publica después en el broker.

```mermaid
sequenceDiagram
    participant API as Caso de uso
    participant DB as Base de datos
    participant R as Relay (cada 500 ms)
    participant B as Kafka o RabbitMQ
    participant C as Consumidor de notificaciones
    API->>DB: UPDATE solicitud + INSERT outbox_messages (una transacción)
    R->>DB: SELECT pendientes FOR UPDATE SKIP LOCKED
    R->>B: publicar y esperar confirmación
    R->>DB: marcar publicado
    B->>C: entregar (idempotente por eventId)
```

| Garantía | Cómo |
|---|---|
| El evento existe si y solo si el cambio se confirmó | Misma base y misma transacción |
| Si el broker cae, nada se pierde | Los mensajes esperan en la tabla; el relay reintenta y salen solos al volver |
| Orden por solicitud | El relay publica del más antiguo al más reciente y se detiene en el primer fallo |
| Varias instancias de la API no publican dos veces | `SELECT … FOR UPDATE SKIP LOCKED` (PostgreSQL y MySQL 8) |
| Entrega "al menos una vez" sin duplicar notificaciones | El consumidor descarta un `eventId` ya procesado |
| La traza no se corta | El outbox guarda el `traceparent` de la petición; la publicación continúa esa traza |
| La tabla no crece sin límite | Los publicados se borran a los 7 días (`app.outbox.retention`) |

**Broker intercambiable (Plug & Play):** `MESSAGING_BROKER=kafka | rabbitmq | none`. Los dos son adaptadores del mismo puerto `MessageBrokerPort`; el outbox, los casos de uso y el consumidor de notificaciones no cambian. Ambos esperan la confirmación del broker:
- **Kafka:** acks de todas las réplicas y productor idempotente.
- **RabbitMQ:** publisher confirms y `mandatory`.

El CI ejecuta el E2E con Kafka (perfil `postgres`) y con RabbitMQ (perfil `mysql`).

<details>
<summary><b>🔌 Probarlo: apagar el broker sin perder eventos</b></summary>

1. `docker compose stop kafka` (o `stop rabbitmq` si usas RabbitMQ).
2. Ejecutar en Bruno `01-flujo-aprobado`: todo responde bien, porque la API no depende del broker para operar.
3. Los eventos quedan pendientes: `select event_type, attempts, last_error from outbox_messages where published_at is null;`. En Grafana sube *Pendientes en el outbox*.
4. `docker compose start kafka`: el relay los publica en segundos y llegan las notificaciones. En la prueba quedaron 7 eventos esperando 14 s y no se perdió ninguno.

</details>

## 🔭 Observabilidad

Observar un sistema es poder responder **qué pasó con una petición y por qué**, sin agregar código para averiguarlo. La API emite las tres señales con el estándar **OpenTelemetry** y las une con el mismo `traceId`:

| Señal | Responde | En este proyecto |
|---|---|---|
| **Trazas** | ¿Por dónde pasó y dónde tardó? | Un span por petición HTTP, por caso de uso, por consulta SQL, por llamada a la central de riesgo y por mensaje (outbox → Kafka o RabbitMQ → consumidor de notificaciones), todo en la traza de la petición original |
| **Métricas** | ¿Cuánto y con qué tendencia? | RED de la API y de cada caso de uso (peticiones, errores, latencia p95), métricas de negocio (aprobadas, negadas, montos), circuit breaker, pool de conexiones, outbox (pendientes, publicados, demora) y broker |
| **Logs** | ¿Qué pasó exactamente? | JSON (formato ECS) con `traceId` y `spanId` en cada línea |

```mermaid
flowchart LR
    subgraph API[API Spring Boot]
        A[Micrometer<br/>Observation API] --> B[OpenTelemetry SDK]
        L[Logback] --> B
    end
    B -- OTLP :4318 --> C[Colector<br/>OpenTelemetry]
    C --> P[(Prometheus<br/>métricas)]
    C --> T[(Tempo<br/>trazas)]
    C --> K[(Loki<br/>logs)]
    P & T & K --> G[Grafana]
```

La app solo conoce el protocolo **OTLP**: cambiar Grafana por Datadog, New Relic, Elastic o Dynatrace es cambiar `OTLP_ENDPOINT`, sin tocar código. Es el mismo principio de los puertos y adaptadores, aplicado a la infraestructura.

**Cómo se instrumenta sin ensuciar el dominio** (ArchUnit prohíbe Micrometer y OpenTelemetry fuera de `infrastructure`):
- `ObservedUseCaseDecorator` envuelve cada caso de uso, igual que el decorador transaccional: un span y el timer `loan.use-case` por llamada, con su resultado (`error=none` o el nombre de la excepción).
- `LoanApplicationMetricsRecorder` escucha los eventos de dominio y cuenta las transiciones de estado y los montos aprobados y desembolsados.
- HTTP, `RestClient`, JDBC, Kafka y RabbitMQ se instrumentan solos al activar la observación; el contexto viaja con el estándar W3C (`traceparent`) en los headers HTTP y de los mensajes.
- `BackgroundNoiseObservationConfig` descarta lo que no aporta: las pasadas del relay cada 500 ms y el SQL que no pertenece a ninguna petición. Sin ese filtro serían cientos de trazas vacías por minuto.

**Levantarlo:**

```bash
OTLP_EXPORT_ENABLED=true docker compose --profile app --profile observability up -d --build
```

Grafana queda en [localhost:3000](http://localhost:3000), sin login, con el dashboard **Loan Origination System** como inicio ([`observability/grafana/dashboards`](observability/grafana/dashboards), versionado como código). Con `./mvnw`: `OTLP_EXPORT_ENABLED=true ./mvnw spring-boot:run` envía a `localhost:4318`.

<details>
<summary><b>🔍 Recorrido para la demo</b></summary>

1. Ejecutar la colección de Bruno: el dashboard muestra solicitudes aprobadas y negadas, tasa de aprobación, montos, tráfico, errores y latencia p95 por ruta y por caso de uso.
2. En *Trazas lentas o con error*, abrir una traza de `risk-assessment`: se ve la cascada HTTP → `AssessRiskService.assess` → consultas SQL → `http get` a la central, con el tiempo de cada tramo.
3. Abrir una radicación (`submission`): primero los `insert` de la transacción (incluido el del outbox) y, después del commit, `outbox publish` → `send` al broker → el consumidor de notificaciones. La traza cruza Kafka o RabbitMQ.
4. Desde cualquier span, *Logs for this span* abre en Loki los logs de esa petición.
5. `docker compose stop risk-bureau` y evaluar de nuevo: la traza muestra los **3 reintentos** de 1 s, el panel del circuit breaker pasa a `open` y los logs `WARN` aparecen con su `traceId`. `docker compose start risk-bureau` lo recupera.
6. Copiar el `X-Trace-Id` de una respuesta (o el `traceId` de un error) y buscarlo en *Explore → Tempo*.

</details>

En las pruebas, el CI y `./mvnw` sin colector la exportación está apagada (`OTLP_EXPORT_ENABLED=false` por defecto): la app no intenta conectarse a nada. El muestreo es del 100 % para la demo; en producción con mucho tráfico se baja con `TRACING_SAMPLING_PROBABILITY`.

## 🔐 Seguridad: OAuth2 con dos proveedores de identidad

La API es un **resource server** OAuth2: no guarda usuarios ni contraseñas. Confía en tokens **JWT** firmados por un proveedor de identidad conocido y decide con sus roles qué puede hacer cada quien. Acepta tokens de **dos proveedores a la vez**:

| Proveedor | Qué es | Dónde pone los roles | Configuración |
|---|---|---|---|
| **Keycloak 26.8** | Servidor de identidad empresarial (Red Hat) | `realm_access.roles` | Realm como código: [`identity/keycloak`](identity/keycloak) |
| **Spring Authorization Server** | Servidor OAuth2 propio, construido con Spring | `roles` | Módulo [`auth-server/`](auth-server) |

```mermaid
sequenceDiagram
    autonumber
    participant C as Cliente (Bruno, Swagger, otra app)
    participant IDP as Keycloak o Spring Authorization Server
    participant API as API (resource server)
    participant D as Dominio
    C->>IDP: POST /token (client_credentials)
    IDP-->>C: JWT firmado (iss, aud, exp, roles)
    C->>API: Authorization: Bearer JWT
    Note over API: 1. Lee iss y elige el proveedor<br/>2. Verifica la firma con su JWKS (en caché)<br/>3. Verifica exp, iss exacto y aud = loan-origination-api<br/>4. Traduce sus roles a ROLE_*
    API->>API: Matriz de permisos por ruta (401 / 403)
    API->>D: Caso de uso con el actor del token
    Note over D: RN-07b: solo el comité decide<br/>lo que está en comité
```

**Cómo está hecho (hexagonal):**
- La seguridad vive en el adaptador de entrada REST ([`shared/infrastructure/security`](src/main/java/com/co/bank/credit/loan_origination_system/shared/infrastructure/security)). El dominio y los casos de uso no saben qué es un token.
- `MultiIssuerAuthenticationConfig` arma un validador por emisor. Un token de un emisor que no está en la lista, firmado con otra clave, vencido o emitido para otra API se rechaza con **401**.
- `ProviderJwtAuthenticationConverter` es el "traductor" de cada proveedor: cada uno guarda los roles en un lugar distinto del token y aquí se normalizan. Agregar un tercer proveedor (Auth0, Okta, Entra ID, incluso uno en la nube) es agregar cuatro propiedades `app.security.providers.<nombre>.*`, sin tocar código.
- **Quién hizo qué sale del token, no del cuerpo de la petición.** `decidedBy` y `disbursedBy` ya no se envían: se toman del usuario autenticado, así nadie puede aprobar "a nombre de" otro.
- **La autorización de negocio está en el dominio.** El rol `analyst` alcanza para llamar a `/approval`, pero aprobar una solicitud que está en comité exige atribución de comité (**RN-07b**). Esa regla la aplica `LoanApplication` con un `Decider`, no la configuración de Spring, y responde **403** con `code: RN-07b`.
- Toda ruta nueva nace cerrada (`denyAll`) hasta que se agregue a la matriz.

<details>
<summary><b>📋 Matriz de permisos</b></summary>

| Rol | Puede |
|---|---|
| `customer` | Registrarse, crear la solicitud, cargar requisitos, radicar, pagar el estudio, subsanar, cancelar y responder la encuesta |
| `analyst` | Evaluar el riesgo, observar, reanudar el estudio, escalar al comité, aprobar o negar dentro de su atribución y desembolsar |
| `committee` | Aprobar o negar las solicitudes que están en comité |
| `admin` | Crear productos, ver estadísticas, vencer solicitudes y los endpoints de Actuator |
| Todos | Consultar clientes, productos, solicitudes, plan de pagos, seguimiento y notificaciones |
| Sin token | `/livez`, `/readyz`, `/actuator/health`, `/actuator/info` y Swagger |

`SecurityApiTest` recorre esta matriz completa: cada ruta con cada rol.

</details>

**Pedir un token a mano.** Cada proveedor tiene cuatro clientes de demostración (`demo-customer`, `demo-analyst`, `demo-committee`, `demo-admin`). El secreto de cada uno es el `IDP_CLIENT_SECRET` del `.env` más un guion y el nombre del cliente:

```bash
curl -s -d grant_type=client_credentials -d client_id=demo-analyst -d client_secret="$IDP_CLIENT_SECRET-demo-analyst" http://localhost:8180/realms/loan-origination/protocol/openid-connect/token
```

```bash
curl -s -d grant_type=client_credentials -d client_id=demo-analyst -d client_secret="$IDP_CLIENT_SECRET-demo-analyst" http://localhost:9000/oauth2/token
```

El `access_token` de la respuesta se pega en **Authorize** de Swagger o se envía como `Authorization: Bearer ...`. La consola de Keycloak está en [localhost:8180](http://localhost:8180) (usuario `admin`, contraseña `KEYCLOAK_ADMIN_PASSWORD`).

<details>
<summary><b>🔍 Demo: dos proveedores, la misma API</b></summary>

1. Con la API corriendo, ejecutar la colección con tokens de Keycloak y después con tokens de Spring Authorization Server (comandos en *Colección de peticiones*). Las dos pasan completas sin reiniciar nada.
2. Consultar una solicitud decidida: `decision.decidedBy` es `service-account-demo-analyst` si el token vino de Keycloak y `demo-analyst` si vino de Spring Authorization Server.
3. Pedir estadísticas con el token del cliente: **403**. Sin token: **401** con `WWW-Authenticate: Bearer`. Con el token de administrador alterado en un carácter: **401**, porque la firma ya no coincide.
4. Escalar una solicitud de más de 50 millones al comité e intentar aprobarla con el token del analista: **403 RN-07b**. Con el token del comité: aprobada.

Medido en local: la colección completa (48 peticiones, 62 aserciones) pasó con cada proveedor contra la misma instancia de la API, y también en las combinaciones del CI (PostgreSQL + Kafka + Keycloak, MySQL + RabbitMQ + Spring Authorization Server, memoria + Spring Authorization Server).

</details>

Para desarrollo los clientes usan `client_credentials` y secretos que llegan por variables de entorno. En producción, las personas entrarían con *authorization code + PKCE* desde el frontend y los secretos irían en un gestor de secretos; la API no cambia, porque solo valida tokens.

## 🚀 CI/CD

Cada push o pull request ejecuta el pipeline de [`.github/workflows/ci.yml`](.github/workflows/ci.yml). La imagen se construye **una sola vez**; lo que se publica es exactamente lo que pasó el escaneo y las pruebas de punta a punta.

```mermaid
flowchart LR
    A[Push o PR] --> B[Build y pruebas<br/>532 pruebas · JaCoCo ≥ 70 %]
    B --> C[Imagen Docker<br/>construida una vez]
    C --> D[Trivy<br/>HIGH/CRITICAL corregibles = falla]
    D --> E1[E2E postgres<br/>Kafka · Keycloak]
    D --> E2[E2E mysql<br/>RabbitMQ · Spring AS]
    D --> E3[E2E memory<br/>Spring AS]
    E1 & E2 & E3 --> F{main o tag v*}
    F -->|sí| G[Publicar en GHCR]
    G -->|tag v*| H[GitHub Release<br/>jar + notas]
```

| Etapa | Qué hace | Cuándo |
|---|---|---|
| Build y pruebas | `./mvnw clean verify`: unitarias, ArchUnit, seguridad, contract tests con Testcontainers (PostgreSQL y MySQL) y cobertura; además, las pruebas de `auth-server` | Siempre |
| Imagen y escaneo | Construye el `Dockerfile` con caché y la escanea con **Trivy**; los hallazgos van a la pestaña *Security* | Siempre |
| E2E | Levanta la imagen con `docker compose` en tres combinaciones en paralelo: `postgres` con Kafka y tokens de Keycloak, `mysql` con RabbitMQ y tokens de Spring Authorization Server, y `memory` sin broker. En cada una ejecuta la colección de Bruno: 48 peticiones, 62 aserciones | Siempre |
| Publicación | Sube la imagen a `ghcr.io/jairocastanedap/loan-origination-system` (`latest` y `sha-…`; en un tag, también `1.2.3` y `1.2`) | Push a `main` y tags `v*` |
| Release | Crea el GitHub Release con el jar y las notas generadas desde los commits | Tags `v*` |

Además:
- **CodeQL** ([`codeql.yml`](.github/workflows/codeql.yml)) analiza el código Java en cada push y PR a `main`/`develop` y cada lunes.
- **Dependabot** ([`dependabot.yml`](.github/dependabot.yml)) abre cada semana PRs hacia `develop` con las versiones nuevas de Maven, de las imágenes de Docker y de las actions.

Publicar una versión:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Usar la imagen publicada, sin compilar nada:

```bash
docker pull ghcr.io/jairocastanedap/loan-origination-system:latest
```

## ✅ Cumplimiento de la rúbrica

| Criterio | Dónde está |
|---|---|
| **Domain** (4) | 4 agregados relacionados (`LoanApplication`, `CreditProduct`, `Customer`, `Survey`) con VOs, invariantes en las fábricas `create`/`reconstitute`, 11 estados con `transitionTo` y 8 eventos de dominio. Sin setters ni anotaciones de framework |
| **Ports** (2) | Un `XxxUseCase` (`@FunctionalInterface`) por caso de uso con su `Command`/`Query`; puertos de salida segregados (`XxxCommandPort`, `XxxQueryPort`, `RiskBureauPort`, `StatusHistoryPort`…); excepciones propias de dominio y de aplicación |
| **Services** (3) | `CreateLoanApplicationService` orquesta cliente, producto y solicitud. Las transacciones las agrega `TransactionalUseCaseDecorator` desde `shared/infrastructure`: un decorador aplicado a todos los casos de uso, sin `@Transactional` en application |
| **Driving** (2) | REST v1 con DTOs, `@RestControllerAdvice`, OpenAPI y **seguridad OAuth2** (resource server que valida JWT de Keycloak y de Spring Authorization Server, con roles por ruta); consumidores de Kafka y de RabbitMQ que invocan el mismo `RegisterNotificationUseCase`, **idempotentes** por `eventId` y con reintentos y *dead letter* (tópico `.DLT` o cola `.dlq`); además, el job programado de vencimiento |
| **Driven** (2) | JPA con entidades y mappers propios, que funciona sobre PostgreSQL o MySQL; los eventos salen por `PublishDomainEventsPort`, se guardan en el **outbox** (`OutboxPort`) y se publican en Kafka o RabbitMQ (`MessageBrokerPort`); la central de riesgo es un cliente REST (`RestClient`) con Resilience4j |
| **Plug & Play** (2) | Perfiles `postgres` ↔ `mysql` ↔ `memory` (todos los puertos de persistencia), `MESSAGING_BROKER=kafka/rabbitmq/none`, `RISK_BUREAU_MODE=simulated/rest` y los proveedores de identidad (Keycloak o Spring Authorization Server, o cualquiera configurado por propiedades), sin recompilar (ver abajo) |
| **Testing** (3) | Dominio sin Spring, servicios con fakes, el adaptador REST aislado con **`@WebMvcTest`** (casos de uso simulados con Mockito: HTTP → comando, validación, errores y permisos), API completa con MockMvc, **contract tests** de puertos con **Testcontainers**: clientes y outbox (memoria, PostgreSQL y MySQL), broker (Kafka y RabbitMQ reales) y central de riesgo (simulada y REST); **seguridad** con tokens firmados por dos proveedores de prueba (firma, emisor, audiencia, expiración y la matriz de permisos completa); **ArchUnit** y **JaCoCo 94 %** |
| **Otros** (2) | **Seguridad OAuth2/JWT** con dos proveedores de identidad y la atribución del comité como regla de dominio, CQRS (puertos de comando y de consulta separados), patrón **Transactional Outbox** con RabbitMQ como broker alternativo, patrón Decorator para transacciones y observación, **observabilidad con OpenTelemetry** (trazas distribuidas, métricas de negocio y RED, logs JSON correlacionados por `traceId`, Grafana con dashboard como código), resiliencia con reintentos y DLT, y **CI/CD con GitHub Actions**: pruebas, imagen escaneada con Trivy, E2E con Bruno en tres combinaciones de base, broker y proveedor de identidad, publicación en GHCR y releases por tag, más CodeQL y Dependabot |

<details>
<summary><b>🔌 Demostración de Plug &amp; Play</b></summary>

1. Arrancar con PostgreSQL y Kafka (`./mvnw spring-boot:run`), registrar datos con la colección de Bruno y ver el evento en [Kafka UI](http://localhost:7086) y las notificaciones en `GET /loan-applications/{id}/notifications`.
2. Detener y arrancar con la otra implementación, sin recompilar:
   - MySQL en lugar de PostgreSQL (`docker compose --profile mysql up -d`): `java -jar target/loan-origination-system-1.3.0.jar --spring.profiles.active=mysql`
   - Persistencia en memoria y sin Kafka: `java -jar target/loan-origination-system-1.3.0.jar --spring.profiles.active=memory`
   - PostgreSQL sin broker: `MESSAGING_BROKER=none java -jar target/loan-origination-system-1.3.0.jar`
   - RabbitMQ en lugar de Kafka (`docker compose --profile rabbitmq up -d`): `MESSAGING_BROKER=rabbitmq java -jar target/loan-origination-system-1.3.0.jar`
   - Con la API en contenedor, la misma imagen y otro perfil: `APP_PROFILE=memory docker compose --profile app up -d app`
   - Central de riesgo REST en lugar de la simulada: `RISK_BUREAU_MODE=rest java -jar target/loan-origination-system-1.3.0.jar`
   - Tokens de otro proveedor de identidad: la colección de Bruno con `--env-var TOKEN_URL=http://localhost:9000/oauth2/token`, contra la misma API sin reiniciarla
3. Repetir el flujo: los casos de uso son los mismos, solo cambian los adaptadores.
4. Ejecutar los contract tests: el de clientes pasa contra la implementación en memoria y contra el mismo adaptador JPA en PostgreSQL y en MySQL; el de la central de riesgo, contra el adaptador simulado y contra el REST con WireMock: `./mvnw test -Dtest='*ContractTest'`

PostgreSQL y MySQL usan **un solo adaptador JPA** por agregado: en hexagonal el adaptador es por tecnología, no por motor. Entre los dos motores solo cambian el driver y la URL (`application-postgres.properties` / `application-mysql.properties`); Hibernate se encarga del dialecto.

</details>

## 📚 Documentación

- [Análisis de requerimientos](docs/01-analisis-de-requerimientos.md): alcance, actores, requerimientos funcionales y no funcionales, reglas de negocio y modelo de dominio.
- [Roadmap de entregas](docs/02-roadmap.md): fases, ramas y detalle de lo construido en cada una.
- [Presentación](docs/sustentacion-loan-origination-system.pptx): 31 diapositivas con el caso, la vista de alto nivel de los componentes, el hexágono en detalle (puertos, adaptadores y dobles de prueba), las carpetas de un módulo, el recorrido real de una evaluación de riesgo, las decisiones por capa, la resiliencia, la observabilidad, el outbox, la seguridad OAuth2, Docker (vista general y detalle), el CI/CD como esquema, el pipeline de CI/CD y el guion de la demo en las notas del orador.

## 🙏 Créditos

El diseño de capas, la organización por módulo, los `XxxConfig` con `@Bean`, el sobre `Response<T>`, el manejo global de errores y la integración con Kafka siguen el proyecto de clase `api-citas-medicas` del curso *Hexagonal Architecture with Java & Spring* (Galaxy Training, instructor Aristedes Novoa). El caso de negocio, el dominio y el resto del código son propios.

## 👤 Autor

**Jairo Alejandro Castañeda Pedraza**
