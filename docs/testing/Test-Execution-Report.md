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

## New acceptance suite

The [15 scripted acceptance cases](UAT-Test-Cases.md) are defined in the [Postman collection](../../postman/Locates%20Lite%20-%20UAT%20Acceptance%20Suite.postman_collection.json) (35 request definitions). CI executes them with Newman and writes a sanitized per-request result. Outcomes for this new suite are pending until a new CI run finishes; prior smoke coverage alone does not establish that all new cases pass.

## Acceptance criteria

All 15 cases and both existing Maven suites should pass, plus the Compose smoke check. Negative cases are expected to return 400/401/403/404/409 where specified. No external business acceptance, production certification or performance testing is claimed.
