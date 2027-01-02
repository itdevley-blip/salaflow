# SalaFlow project status

**Phase 04 complete.** The owner approved [U3](docs/DECISIONS.md#u3-school-permissions), [U4](docs/DECISIONS.md#u4-school-isolation) and the merge of [PR #6](https://github.com/itdevley-blip/salaflow/pull/6). Local and remote `main` matched at `245d0501aa6297cb74765415b94be58ab913ae18`. [SF-040 verification](tasks/HISTORY.md) covered all six roles and school isolation with synthetic records in a local environment.

**Phase 05 — SF-050B.** The owner approved the [SF-050A merge](https://github.com/itdevley-blip/salaflow/pull/9) at `182bb92dc83c2db824ba1a365aa34948dc041592` and authorized SF-050B publication and merge after successful checks. The [navigation shell](frontend/src/app/app/layout.tsx) uses synthetic memberships. See [verification history](tasks/HISTORY.md).

**Next.** Await separate approval for [SF-050C](tasks/CURRENT_TASK.md). No integration work has started. The [browser context API](docs/API.md#proposed-sf-050c-browser-context) remains proposed.

## Open decisions and production blockers

- [U5 and U6](docs/DECISIONS.md#unresolved-decisions), final documentation and wider architecture approvals remain open.
- [Container risks](docs/DEPLOYMENT.md#image-review) remain unresolved. The SF-040 rescan found 1 critical and 32 high findings in PostgreSQL and 1 high finding in Keycloak. Use only local synthetic data.
- Production storage, migrations, audit retention, backup and recovery verification, CI checks and deployment controls remain outstanding. The [local access probe](docs/API.md#local-school-access) verifies authorization decisions only. Business operations must enforce their own checks. No production release is approved.
