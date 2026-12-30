# Locates Lite — Logistics & Shipment Tracking

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.4-blue)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-4.0.0-black)
![Redis](https://img.shields.io/badge/Redis-7.4-red)
![Build and test](https://github.com/Nirmal2104/locates-lite/actions/workflows/ci.yml/badge.svg)

Locates Lite is a Java/Spring Boot backend portfolio project for managing shipments and
tracking delivery milestones. Two independently runnable services communicate asynchronously
through Kafka. MySQL is the source of truth; Redis accelerates repeated tracking queries.

## Architecture

```mermaid
flowchart LR
    Client[Postman / Swagger] -->|Login| S[Shipment Service :8081]
    Client -->|Bearer JWT| S
    Client -->|Bearer JWT| T[Tracking Service :8082]
    S --> SD[(shipment_db)]
    S -->|After commit| K[Kafka shipment-events]
    K -->|Consume + deduplicate| T
    T --> TD[(tracking_db)]
    T <-->|Cache-aside + TTL| R[(Redis)]
```

| Component | Responsibility |
|---|---|
| Shipment Service | Create shipments, retrieve data, enforce status transitions, issue JWTs, publish Kafka events |
| Tracking Service | Persist tracking events, retrieve ordered history/latest status, consume Kafka and cache reads |
| MySQL | Two schemas owned logically by their respective services |
| Kafka | Asynchronous shipment notifications, keyed by tracking number |
| Redis | Optional read cache, 120-second TTL, invalidate both history/latest after successful writes |
| Spring Security | Stateless bearer JWT verification and read/write authorization |
| Spring AOP | Service execution duration and outcome logging without arguments or credentials |

## Run locally

### Option A — full stack with Docker Compose (recommended)

Requires Docker Desktop with Compose. No external cloud account is needed.

```powershell
git clone https://github.com/Nirmal2104/locates-lite.git
cd locates-lite
Copy-Item .env.example .env
code .env
```

Set the existing MySQL credentials (or choose new ones for a fresh install). Set unique
`ADMIN_PASSWORD` and `VIEWER_PASSWORD` (12–72 UTF-8 bytes) and a random `JWT_SECRET`
(at least 32 bytes). Generate a cryptographically random secret in PowerShell using:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Use the command's output for the JWT secret. Do not commit `.env`.
Use simple alphanumeric or generated hex credentials for this demo to avoid quoting issues.

```powershell
docker compose --profile app config --quiet
docker compose --profile app up -d --build
docker compose --profile app ps -a
```

The one-time MySQL and Kafka initializer containers should exit with code zero.
MySQL, Kafka, Redis and the two Java applications should stay running.
Existing database volumes are preserved; changing MySQL credentials in `.env` does
not automatically rotate an existing database password.

### Option B — run Java services from VS Code

Requires Java 25 and Docker Desktop. Run infrastructure from the repository root:

```powershell
docker compose up -d
```

In two separate terminals:

```powershell
cd shipment-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd tracking-service
.\mvnw.cmd spring-boot:run
```

On Linux/macOS, use `bash mvnw spring-boot:run`. Do not run both options simultaneously
because ports 8081 and 8082 would conflict.

## Authentication and API demo

The demo has two environment-configured users: `admin` (read/write) and `viewer` (read-only).
Passwords are hashed with BCrypt at startup; there is no public registration or user database.
Tokens expire after 30 minutes and use a shared HS256 signing key, issuer and audience.
Never expose the local stack to the internet; production needs TLS, a dedicated identity provider,
asymmetric signing/rotation, per-tenant authorization, rate limiting, and separate DB users.

1. POST `http://localhost:8081/api/v1/auth/login` with:
   ```json
   {"username":"admin","password":"<your ADMIN_PASSWORD from .env>"}
   ```
2. Copy `accessToken` from the response. Add `Authorization: Bearer <token>`
   to protected requests in Postman, or click **Authorize** in Swagger UI on each service.
3. POST `/api/v1/shipments` at 8081:
   ```json
   {"senderName":"Rahul","receiverName":"Amit","origin":"Pune","destination":"Mumbai"}
   ```
4. Copy the returned tracking number. GET `/api/v1/tracking/{trackingNumber}/latest` at 8082.
   Kafka is asynchronous, so retry after a few seconds if the event has not arrived.
5. PATCH `/api/v1/shipments/{trackingNumber}/status` with `{"status":"PICKED_UP"}`.
6. GET `/api/v1/tracking/{trackingNumber}/history` at 8082 to see the automatically recorded events.

### Endpoints

| Service | Method | Path | Success | Scope |
|---|---|---|---|---|
| Shipment | POST | `/api/v1/auth/login` | 200 | Public |
| Shipment | POST | `/api/v1/shipments` | 201 | write |
| Shipment | GET | `/api/v1/shipments` | 200 | read |
| Shipment | GET | `/api/v1/shipments/{trackingNumber}` | 200 | read |
| Shipment | PATCH | `/api/v1/shipments/{trackingNumber}/status` | 200 | write |
| Tracking | POST | `/api/v1/tracking/events` | 201 | write |
| Tracking | GET | `/api/v1/tracking/{trackingNumber}/history` | 200 | read |
| Tracking | GET | `/api/v1/tracking/{trackingNumber}/latest` | 200 | read |

Manual tracking event creation is a demo/admin override; normal lifecycle changes should
originate in Shipment Service to avoid inconsistent histories.

| Error | Meaning |
|---|---|
| 400 | Invalid input or malformed JSON |
| 401 | Missing/invalid/expired token or incorrect credentials |
| 403 | Authenticated but missing required scope |
| 404 | Shipment or tracking history not found |
| 409 | Invalid shipment lifecycle transition |

### Shipment lifecycle

```mermaid
flowchart LR
    CREATED --> PICKED_UP --> IN_TRANSIT --> OUT_FOR_DELIVERY --> DELIVERED
    CREATED --> CANCELLED
```

Delivered and cancelled are terminal states.

### API documentation

| | Shipment Service | Tracking Service |
|---|---|---|
| Swagger UI | [8081](http://localhost:8081/swagger-ui/index.html) | [8082](http://localhost:8082/swagger-ui/index.html) |
| OpenAPI JSON | [8081](http://localhost:8081/v3/api-docs) | [8082](http://localhost:8082/v3/api-docs) |
| Health | [8081](http://localhost:8081/actuator/health) | [8082](http://localhost:8082/actuator/health) |

<details>
<summary>Swagger screenshots from earlier development milestones</summary>

![Shipment API](docs/swagger-ui.png)
![Tracking API](docs/tracking-swagger-ui.png)
</details>

## Testing and CI

JUnit 5 and Mockito tests cover shipment lifecycle, post-commit publishing, tracking
event deduplication, missing records, cache hits/misses/fallback/eviction and JWT issuance.
Spring Boot context tests use H2 with Kafka listeners disabled and test-only credentials.

```powershell
cd shipment-service
.\mvnw.cmd clean verify
cd ..\tracking-service
.\mvnw.cmd clean verify
cd ..
```

Run the full-stack smoke test from the repository root after starting all Docker services
(requires Python 3 and Docker Compose):

```powershell
python scripts/smoke_test.py
```

The script checks authentication, viewer permissions, validation, the full shipment
lifecycle, automatic Kafka tracking, Redis TTL and cache invalidation.
GitHub Actions is configured to run both Maven builds and the Compose smoke test.
See the [Actions page](https://github.com/Nirmal2104/locates-lite/actions) for actual run results.

Import `postman/Locates Lite - Tracking Service.postman_collection.json` for the earlier
manual tests (set collection variables and obtain a token first). For a fresh end-to-end flow,
use the new `postman/Locates Lite - Authenticated Demo.postman_collection.json`.

## QA and business acceptance

- [Business Requirements Document (BRD)](docs/Business-Requirements.md): business rules, scope, acceptance criteria and traceability.
- [Standard Operating Procedure (SOP)](docs/SOP.md): local startup, test execution, incident triage and safe shutdown.
- [15 UAT scenarios](docs/testing/UAT-Test-Cases.md) ([Excel workbook](docs/testing/UAT-Test-Cases.xlsx)): positive and negative scenarios mapped to requirements.
- [Postman acceptance collection](postman/Locates%20Lite%20-%20UAT%20Acceptance%20Suite.postman_collection.json): 35 scripted requests, automatically captures JWTs and tracking numbers.
- [Test execution report](docs/testing/Test-Execution-Report.md) and [defect report](docs/testing/Defect-Report.md): actual evidence, known issues and limitations.

Run `python scripts/run_uat.py` against the ready local Compose stack (Python 3, Node.js/npm required).
CI executes the same collection through Newman and uploads a sanitized case-level result artifact.

**Verified acceptance result:** 15/15 scenarios passed, zero failed ([GitHub Actions evidence](https://github.com/Nirmal2104/locates-lite/actions/runs/52752970708)).
This is **simulated UAT for a portfolio project**, not formal client acceptance or a production certification.

## Repository layout

```text
locates-lite/
├── .github/workflows/ci.yml
├── docs/
├── infra/mysql/01-tracking.sql
├── postman/
├── scripts/smoke_test.py
├── shipment-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main + src/test
├── tracking-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main + src/test
├── .env.example
└── docker-compose.yml
```

## Engineering trade-offs and next steps

- Publishing is scheduled **after** the database transaction commits. A broker failure or
  process crash can still lose a notification; a transactional outbox is a future improvement.
- Event IDs have a unique constraint and duplicate deliveries are checked before insertion.
  This is duplicate mitigation, not a claim of exactly-once processing.
- Redis uses cache-aside and a bounded TTL; Redis failures fall back to MySQL.
  An in-flight read can repopulate the cache around invalidation, so eventual consistency
  is expected. Stronger consistency would require a versioned cache strategy.
- The project uses one local MySQL instance with two logical schemas, a single broker,
  local-only ports and Hibernate schema auto-update for simplicity. Production would use
  migrations, independent DB credentials, replication and infrastructure security.
- CI builds and tests the local container stack; it is not a hosted production deployment.

Stop without deleting persistent data: `docker compose --profile app down`.
Only use `down -v` for disposable test environments — it deletes named volumes and data.

## Author

**Nirmal Neve** · [GitHub](https://github.com/Nirmal2104)
