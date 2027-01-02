# SalaFlow project status

**Phase 04 complete.** The owner approved [U3](docs/DECISIONS.md#u3-school-permissions), [U4](docs/DECISIONS.md#u4-school-isolation) and the merge of [PR #6](https://github.com/itdevley-blip/salaflow/pull/6). Local and remote `main` matched at `245d0501aa6297cb74765415b94be58ab913ae18`. [SF-040 verification](tasks/HISTORY.md) covered all six roles and school isolation with synthetic records in a local environment.

**Phase 05 — SF-050C.** [PR #10](https://github.com/itdevley-blip/salaflow/pull/10) merged SF-050B at `43dbaaaf489da1b5cc2ab8e014fa07d80af72a17`. The owner approved the [local context contract](docs/API.md#sf-050c-browser-context) and dashboard integration. The [verified local dashboard](tasks/HISTORY.md) uses Spring sessions and authorized school navigation. Sample labels and the bounded local directory require production replacements. No authorized dashboard counts exist yet.

**Next.** The owner authorized [SF-050C](tasks/CURRENT_TASK.md) publication and merge after checks. Phase 06 is unstarted and requires separate approval.

## Open decisions and production blockers

- [U5 and U6](docs/DECISIONS.md#unresolved-decisions), final documentation and wider architecture approvals remain open.
- [Container risks](docs/DEPLOYMENT.md#image-review) remain unresolved. The SF-040 rescan found 1 critical and 32 high findings in PostgreSQL and 1 high finding in Keycloak. Use only local synthetic data.
- Production storage, migrations, audit retention, backup and recovery verification, CI checks and deployment controls remain outstanding. The [local access probe](docs/API.md#local-school-access) verifies authorization decisions only. Business operations must enforce their own checks. No production release is approved.
