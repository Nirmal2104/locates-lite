# Defect report — Locates Lite

## Issue register

| ID | Category | Severity | Observed behavior | Expected behavior | Status / evidence |
|---|---|---|---|---|---|
| DEF-001 | CI readiness / test harness | Medium (blocked automated integration) | Integration aborted on connection reset during application startup. | Wait for service readiness before assertions. | Fixed and retested: [failed run](https://github.com/Nirmal2104/locates-lite/actions/runs/52281176721), [fix dba8610](https://github.com/Nirmal2104/locates-lite/commit/dba8610), [passing main run](https://github.com/Nirmal2104/locates-lite/actions/runs/52282325155). |
| OBS-001 | Tester usage, not product defect | Informational | Local Swagger POST initially returned 401 for expired or malformed JWT; new full token returned 201. | Invalid JWT rejected; valid admin token accepted. | Resolved by fresh login and copying only the raw complete token. User demonstration on 28 Dec 2026. No secrets/screenshots retained here. |

### DEF-001 reproduction and resolution

1. Run the Docker full-stack integration workflow while services initialize.
2. Observed: `ConnectionResetError: [Errno 104] Connection reset by peer`; integration job exited 1 (28 December 2026).
3. Cause: readiness polling did not tolerate a transient transport error.
4. Fix: readiness wait retries HTTP/transport errors while polling both health endpoints. No production business rule changed.
5. Retest: main CI run 52282325155 passed both Maven jobs and the Docker smoke job.

### Known limitations / improvement backlog

These are documented design constraints, not defects discovered by this UAT run:

- No transactional outbox: broker/process failure after database commit can lose notifications.
- Cache-aside has eventual consistency; concurrent reads may repopulate stale cache during invalidation.
- Demo users are environment-configured; no per-tenant or customer-level access control.
- Manual tracking overrides can create history independent of an existing shipment.
- Single local broker and MySQL instance; no production HA, migration strategy or cloud deployment.

## New UAT suite

The [30 December 2026 UAT run](https://github.com/Nirmal2104/locates-lite/actions/runs/52752970708) completed with 15 passed, 0 failed and 0 not run. No new defects were observed in these scenarios. Expected negative API responses are not defects; this does not prove the application is defect-free.

## Defect template for future execution

Record ID, test/requirement ID, build/commit, environment, severity, reproduction steps, expected, actual, sanitized evidence, status, fix commit and retest result. Never include passwords, JWTs, or real shipment personal data.
