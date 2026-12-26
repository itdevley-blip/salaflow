# Current task

## Task ID and phase

SF-020 — Phase 02, Docker and Local Infrastructure.

## Objective

Run a reproducible local PostgreSQL service and verify readiness and persistence.

## Scope

Provide a pinned [Compose service](../compose.yaml), local credential setup, a named volume, an authenticated health check and an isolated verification script.

## Relevant references

- [Project status](../PROJECT_STATUS.md), [roadmap](../docs/ROADMAP.md) and [history](HISTORY.md)
- [Operations](../docs/DEPLOYMENT.md#local-postgresql), [database boundaries](../docs/DATABASE.md) and [test procedure](../docs/TESTING.md#local-postgresql)

## Acceptance criteria

- Validate Compose, restrict the host port to loopback and keep credentials out of Git.
- Verify authenticated SQL readiness and rejection of missing and incorrect credentials.
- Confirm a synthetic row survives removal and recreation of its container on the same volume.

## Task-specific constraints

Local synthetic data only. No application changes, product schema, migrations, identity services or deployment.

## Authorization status

Owner authorized SF-020, closing verification, a commit and push to `feature/SF-020-docker-local-infrastructure` and a PR targeting `main`. Merge and Phase 03 require separate authorization.

## Execution status

Verified on Linux amd64 from `79e971c` plus the SF-020 changes with Docker 29.9.2 and Compose 2.40.3.

- `docker compose config --quiet` and `docker compose up -d --wait --wait-timeout 90 postgres` exited 0. A host TCP query confirmed PostgreSQL 17.12, UTF-8, SCRAM authentication and no public tables. An incorrect password was rejected.
- `./scripts/verify-postgres.sh` exited 0. Both containers became healthy, passwordless TCP failed and the recreated service returned the original marker. The regular development volume was untouched.
- In a separate project, changing only the secret against the initialized volume produced ten failed probes and an unhealthy state. Both test projects were removed.
- Closing verification repeated the health and persistence checks and confirmed that the running image matched the [Trivy scan](../docs/DEPLOYMENT.md#image-review). The critical and high findings remain open for review.
