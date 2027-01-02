# Current task

## Task ID and phase

SF-040 — Phase 04, RBAC and multi-tenancy.

## Objective

Enforce and verify explicit role permissions and school isolation.

## Scope

Spring session identity, backend authorization, the local PostgreSQL access schema and security tests.

## Relevant references

- [U3](../docs/DECISIONS.md#u3-school-permissions), [U4](../docs/DECISIONS.md#u4-school-isolation) and [school isolation](../docs/SECURITY.md#school-isolation)
- [Database controls](../docs/DATABASE.md#school-access-storage) and [verification](../docs/TESTING.md#school-access-verification)

## Acceptance criteria

- Exercise all six roles. Deny unrelated resources, inactive membership, wrong actions and cross-school requests.
- Verify permission changes without signing in again. Keep platform grants separate.
- Verify RLS under a restricted role, missing context, transaction reuse and tenant foreign keys.

## Task-specific constraints

Local synthetic data only. No Phase 05, deployment or product workflows.

## Authorization status

The owner approved SF-040, U3, U4, closing verification, a feature commit, push and PR to main. Merge and Phase 05 remain unauthorized.

## Execution status

Local implementation on Linux from `e574a05` plus SF-040 changes. Java 21 Maven Wrapper clean verification passed 36 tests with zero skips. See [history](HISTORY.md) for local integration results and limitations.

`./mvnw -B -ntp -C clean verify`, `python3 -IBu scripts/verify-school-access.py` and `./scripts/verify-postgres.sh` exited 0. V001 passed on an empty database and alongside a retained SF-020 marker. Trivy 0.70.0 found no vulnerabilities in 66 packaged Java dependencies with the 2026-12-31 database. The earlier container findings remain open. No live school data, dashboard or production audit store was tested.

The SF-030 Keycloak and browser-session regression scripts each exited 0 on a direct rerun after an ambiguous outer shell status. The 24 changed files passed link, whitespace and secret checks.
