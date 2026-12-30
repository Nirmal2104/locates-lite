# Standard operating procedure — local operations and UAT

**Version 1.0 | 30 December 2026 | Audience:** developer, tester and demo operator

## 1. Prepare a safe test environment

Use Windows PowerShell or equivalent shell with Docker Desktop, Git, Postman, and optionally Python 3 plus Node.js/npm (Newman CLI runner). For separate Java builds, use Java 25 and the Maven wrappers.

```powershell
git clone https://github.com/Nirmal2104/locates-lite.git
cd locates-lite
Copy-Item .env.example .env
code .env
```

For an existing checkout, use `git status` and `git pull --ff-only origin main` instead. **Do not overwrite an existing .env**. Set the MySQL credentials, a random JWT secret (at least 32 bytes), and distinct admin/viewer passwords (12–72 bytes; simple generated hex values recommended). Existing MySQL volumes require their existing credentials. Never commit .env or export populated Postman credentials.

## 2. Start and verify

```powershell
docker compose --profile app config --quiet
docker compose --profile app up -d --build
docker compose --profile app ps -a
Invoke-RestMethod http://localhost:8081/actuator/health
Invoke-RestMethod http://localhost:8082/actuator/health
```

Wait for both health results to show UP. Initializer containers exiting 0 are expected. Do not run duplicate Java instances on ports 8081/8082.

## 3. Execute acceptance tests

1. Import [Locates Lite - UAT Acceptance Suite](../postman/Locates%20Lite%20-%20UAT%20Acceptance%20Suite.postman_collection.json) into Postman.
2. Set a private local environment with `adminPassword` and `viewerPassword` from .env. Default URLs are localhost:8081/8082. Do not share or persist actual secrets in exported collection files.
3. Use **Collection Runner**, select the new collection, set iterations to 1 and delay to 1000 ms. Run in the defined order. Tokens and tracking references are captured in collection variables. Each run creates new synthetic shipments.
4. Validate expected vs actual status and business assertions against the [UAT cases](testing/UAT-Test-Cases.md). The Kafka checks retry at most 30 attempts; do not treat a transient missing event as a defect before the retry limit.
5. Alternative automated execution from root:

```powershell
python scripts/smoke_test.py
python scripts/run_uat.py
```

The first script checks full-stack readiness, auth, lifecycle, Kafka and Redis TTL/invalidation. The second uses Newman 6.2.1 (requires npm package access) to run the same Postman collection and writes sanitized `test-results/uat-summary.json`. Raw reports containing credentials are temporary and are not uploaded. Do not run both on a production/shared-data system.

## 4. Check APIs manually (Swagger)

Open [Shipment Swagger](http://localhost:8081/swagger-ui/index.html) and [Tracking Swagger](http://localhost:8082/swagger-ui/index.html). Login at POST /api/v1/auth/login using admin credentials, then copy the entire accessToken value only into Authorize (no quotes, property name or Bearer prefix). Authorize separately on tracking Swagger. A new JWT is needed after expiry (30 minutes).

Demo flow: create shipment (201), copy its tracking number, retrieve (200), progress through legal statuses, retrieve tracking history (200), then attempt cancellation after delivery (409 expected).

## 5. Troubleshoot

| Symptom | Action |
|---|---|
| 401 Unauthorized | Check login credentials; generate fresh JWT; copy full three-part token. No password or token in evidence. |
| 403 Forbidden | Use admin for writes; viewer is read-only. No code change needed when expected. |
| 400 Bad Request | Check request body, required fields and status enum. |
| 404 tracking | Confirm reference and both services; wait for asynchronous Kafka processing. Check consumer logs if timeout persists. |
| 409 Conflict | Check current status and transition rules. Expected for prohibited transitions. |
| Connection refused / startup reset | Confirm Docker and health endpoints; allow startup to complete; inspect Compose logs. |
| DB access denied | Check existing volume credentials; do not delete volumes to troubleshoot unless disposable. |
| Kafka or Redis issue | Inspect service status and component logs; use smoke test for Redis TTL/invalidation. |

```powershell
docker compose --profile app ps -a
docker compose --profile app logs --tail=100 shipment-service tracking-service
docker compose logs --tail=50 kafka redis mysql
```

## 6. Record and triage findings

Record test ID, date/time, commit/CI run, steps, expected/actual behavior, status, reproducibility, severity and sanitized evidence. Mark expected 4xx responses PASS when assertions match. Do not mark skipped/blocked tests PASS or create fake product defects. Use the [defect report](testing/Defect-Report.md) and retest after a fix; retain the original failure and verified fix reference.

## 7. Stop safely

```powershell
docker compose --profile app down
```

This preserves named volumes. Only on a disposable test environment with explicit intent, use `down -v` to delete all test data. Clear local Postman credential/token values after demos. Review Git changes before pushing; .env and results with credentials must never be tracked.
