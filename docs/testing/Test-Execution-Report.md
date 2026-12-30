# Test execution report — Locates Lite

## Verified baseline

Run: [GitHub Actions 52282325155](https://github.com/Nirmal2104/locates-lite/actions/runs/52282325155), 28 December 2026, main commit `ac2f805fb5c44d6ea80ee4a479c0b7d7f4d16f8c`.
Environment: GitHub-hosted Ubuntu, Java 25, Docker Compose with fresh MySQL 8.4, Kafka 4.0 and Redis 7.4.

| Suite | Executed | Passed | Failed / errors / skipped |
|---|---:|---:|---|
| Shipment Maven tests | 8 | 8 | 0 / 0 / 0 |
| Tracking Maven tests | 10 | 10 | 0 / 0 / 0 |
| Docker integration smoke | 1 job | 1 | 0 |

The integration log reported PASS for authentication, authorization, validation, shipment lifecycle, Kafka history and Redis TTL/invalidation.

## Acceptance execution — 30 December 2026

**Run:** [GitHub Actions 52752970708](https://github.com/Nirmal2104/locates-lite/actions/runs/52752970708) (PR #2, tested commit `b0747c6d67be05d99dff577ae2a9175a7a1ac7ac`).
**Environment:** GitHub-hosted Ubuntu, Docker Compose (fresh test database, Kafka and Redis), Newman 6.2.1. Both Maven jobs, Docker smoke and Postman step succeeded.

| Metric | Actual |
|---|---:|
| Acceptance cases | 15 |
| Passed | 15 |
| Failed | 0 |
| Not run | 0 |
| Pass rate | 100% |
| Postman request definitions exercised | 35 |
| Newman exit code | 0 |
| Newman runner failures | 0 |

The new suite was executed, not simply designed. The [sanitized UAT result artifact](https://github.com/Nirmal2104/locates-lite/actions/runs/52752970708/artifacts/18241338530) contains per-request status, attempt counts and assertion counts (GitHub artifact retention applies). The table below is the durable summary transcribed from the integration job log; for UAT-02, the HTTP 401 assertion passed but GitHub masked part of the printed line. Request definitions may be retried for Kafka readiness; 35 does not represent a claimed exact count of network attempts.

| Case | Scenario | Observed HTTP responses (request labels) | Result |
|---|---|---|---|
| UAT-01 | Admin authentication | Login admin = 200 | PASS |
| UAT-02 | Incorrect credentials | Reject wrong password = 401 (assertion passed; see note above) | PASS |
| UAT-03 | Unauthenticated access | Reject anonymous shipment reads = 401; Reject anonymous tracking reads = 401 | PASS |
| UAT-04 | Malformed JWT | Reject malformed token = 401 | PASS |
| UAT-05 | Viewer read-only access | Login viewer = 200; Viewer can list shipments = 200; Viewer cannot create shipment = 403; Viewer cannot write tracking event = 403 | PASS |
| UAT-06 | Validate invalid shipment input | Reject blank sender = 400; Reject malformed JSON = 400 | PASS |
| UAT-07 | Create valid shipment | Create shipment = 201 | PASS |
| UAT-08 | Retrieve persisted shipment | Get new shipment = 200; List contains new shipment = 200 | PASS |
| UAT-09 | Unknown records | History not found = 404; Latest event not found = 404; Shipment not found = 404 | PASS |
| UAT-10 | Reject invalid lifecycle operations | Block skipped milestones = 409; Reject missing status = 400; State unchanged = 200 | PASS |
| UAT-11 | Complete delivery lifecycle | Advance to DELIVERED = 200; Advance to IN_TRANSIT = 200; Advance to OUT_FOR_DELIVERY = 200; Advance to PICKED_UP = 200 | PASS |
| UAT-12 | Delivered terminal state | Block cancellation after delivery = 409; Delivered state unchanged = 200 | PASS |
| UAT-13 | Cancel before pickup | Block pickup after cancellation = 409; Cancel new shipment = 200; Cancelled state unchanged = 200; Create separate cancellation shipment = 201 | PASS |
| UAT-14 | Kafka tracking history and latest event | Verify complete chronological history = 200; Wait for delivered tracking event = 200 | PASS |
| UAT-15 | Manual tracking override | Create isolated manual event = 201; Retrieve latest manual event = 200; Retrieve manual history = 200 | PASS |

## Coverage and interpretation

- All 15 scenario groups and their 35 request definitions passed their scripted assertions. Negative HTTP responses were expected, including 400 validation errors, 401 unauthenticated, 403 read-only writes, 404 missing data and 409 invalid lifecycle changes.
- The existing Docker smoke test verified Kafka history and Redis TTL/invalidation. The Maven baseline had 18 passing tests; the new run's two Maven jobs also succeeded.
- No new failed acceptance cases were observed in this run. See [defect report](Defect-Report.md) for the previously resolved readiness defect and known limitations.
- This is a **simulated technical acceptance test**, not formal customer UAT approval, production certification, performance testing or a penetration-test result.

## Reproduce

Start the disposable full stack, run `python scripts/smoke_test.py` then `python scripts/run_uat.py`, or use the Postman Collection Runner. See [SOP](../SOP.md). The Excel tracker is editable for future runs; update observed results only after verification.
