# SalaFlow project status

**Phase 04 — RBAC and multi-tenancy.** [SF-040](tasks/CURRENT_TASK.md) implements local access checks for the six PRD roles. The owner approved [U3](docs/DECISIONS.md#u3-school-permissions) and [U4](docs/DECISIONS.md#u4-school-isolation). The [verification](docs/TESTING.md#school-access-verification) uses an isolated PostgreSQL instance, a real Keycloak session and synthetic authorization metadata. No business workflows or dashboard are included.

- PR #5 merged SF-030 at `e574a05`. SF-040 work is on `feature/SF-040-rbac-multi-tenancy` pending review. Phase 05 has not started.
- [U5 and U6](docs/DECISIONS.md#unresolved-decisions), [container findings](docs/DEPLOYMENT.md#local-keycloak), final documentation and wider architecture approvals remain open. Production storage, audit retention and deployment are outside this verification.
- See the [history](tasks/HISTORY.md) for earlier milestones, approval boundaries and review findings.
