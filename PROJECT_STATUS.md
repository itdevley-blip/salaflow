# SalaFlow project status

**Phase 03 — Authentication and Keycloak.** [SF-030](tasks/CURRENT_TASK.md) verified the local authorization code flow, token renewal, expiry, logout and revocation against Keycloak and Spring Security. Chromium verified the same-origin Spring session page and the independent bearer probe. The Next.js placeholder has no product login yet.

- **Phase 00** is approved. **Phase 01.1** passed report-level review. See the [history](tasks/HISTORY.md) for verified work and open review findings.
- The owner approved [U1](docs/DECISIONS.md#u1-integration-review) on 2026-12-25, resolving REV-09. [U3–U6](docs/DECISIONS.md#unresolved-decisions) remain open. Final documentation and wider [architecture](docs/ARCHITECTURE.md) approvals remain pending.
- PR #4 merged SF-020 at `ab2bbd0`. SF-030 is on `feature/SF-030-authentication-keycloak`. PostgreSQL remains independent of identity verification.
- [U2 and REV-04](docs/DECISIONS.md#u2-browser-session-evaluation) were approved by the owner during SF-030 closing verification. Spring owns server-side sessions. Auth.js is deferred. [Image findings](docs/DEPLOYMENT.md#local-keycloak) remain open. [Phase 04](docs/ROADMAP.md) has not started.
