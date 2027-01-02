# SalaFlow project status

**Phase 04 complete.** The owner approved [U3](docs/DECISIONS.md#u3-school-permissions), [U4](docs/DECISIONS.md#u4-school-isolation) and the merge of [PR #6](https://github.com/itdevley-blip/salaflow/pull/6). Local and remote `main` matched at `245d0501aa6297cb74765415b94be58ab913ae18`. [SF-040 verification](tasks/HISTORY.md) covered all six roles and school isolation with synthetic records in a local environment.

**Phase 05 planning.** [PR #7](https://github.com/itdevley-blip/salaflow/pull/7) merged at `818f93ce299487a84d4213a1e8de715dfcf0d336`. The [three planned tasks](tasks/CURRENT_TASK.md) cover components (SF-050A), navigation (SF-050B) and dashboard integration (SF-050C). All await visual design approval and implementation authorization. The [browser context API](docs/API.md#proposed-sf-050c-browser-context) is proposed only.

## Open decisions and production blockers

- [U5 and U6](docs/DECISIONS.md#unresolved-decisions), final documentation and wider architecture approvals remain open.
- [Container risks](docs/DEPLOYMENT.md#image-review) remain unresolved. The SF-040 rescan found 1 critical and 32 high findings in PostgreSQL and 1 high finding in Keycloak. Use only local synthetic data.
- Production storage, migrations, audit retention, backup and recovery verification, CI checks and deployment controls remain outstanding. The [local access probe](docs/API.md#local-school-access) verifies authorization decisions only. Business operations must enforce their own checks. No production release is approved.
