# Current task

## Task ID and phase

SF-030 — Phase 03, Authentication and Keycloak.

## Objective

Verify sign-in, token handling and logout against a real local identity provider. Implement the approved U2 session flow and review image vulnerabilities.

## Scope

An isolated local Keycloak realm, an opt-in Spring Security authentication probe, automated tests and a same-origin Spring session page.

## Relevant references

- [Project status](../PROJECT_STATUS.md), [history](HISTORY.md) and [roadmap](../docs/ROADMAP.md)
- [U2](../docs/DECISIONS.md#u2-browser-session-evaluation), [security](../docs/SECURITY.md) and [verification](../docs/TESTING.md#keycloak-authentication)

## Acceptance criteria

- Verify authorization code with PKCE, invalid login, token rejection, expiry, rotation, revocation and logout.
- Verify CSRF, cookie attributes, session rotation, concurrent refresh, idle expiry and SSO logout.
- Preserve public health and deny the probe by default.

## Task-specific constraints

Synthetic data on loopback only. No school roles, permissions, tenant workflows, application schema changes or deployment.

## Authorization status

Owner approved U2, SF-030 closing verification and a feature PR. Merge, deployment and Phase 04 are not authorized.

## Execution status

Verified on Linux from `ab2bbd0` plus SF-030 changes. Keycloak 26.8.4 and PostgreSQL reported healthy. Maven Wrapper clean verification passed 23 tests with no skips on Java 21. Chromium and the packaged backend passed the [local verification](../README.md#verify-authentication-locally), including actual expiry, logout and revocation before expiry, and rejection of reused refresh credentials. The commands exited 0.

The [image review](../docs/DEPLOYMENT.md#local-keycloak) remains open. Trivy detected no findings in the 63 scanned runtime Java packages. Chromium verified the Spring session criteria with a one-minute test idle limit. Frontend lint, typecheck, build and audit passed. PostgreSQL health and persistence passed.
