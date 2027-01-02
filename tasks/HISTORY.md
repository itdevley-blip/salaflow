# Task history

## Verified milestones

| Phase | Work and verification | Blockers and approvals |
| --- | --- | --- |
| 00 | Read-only discovery confirmed an empty checkout on `work`, GitHub read access and a responsive Docker Engine. | Approved per the Phase 01.1.1 brief. Only a Java runtime was found. Neither `javac` nor `mvn` was on PATH. Outbound access was restricted. |
| 01.1 | Implemented documentation and engineering standards. Verified 16 files, 50 internal links and 46 ignore-rule cases. No application code. | Project Manager report-level review passed. Independent document approval and owner sign-off remain pending. |
| 01.1.1 | Added the Khmer policy, reviewed all 16 files and prepared the Git plan. Verified 50 links and preservation of all 20 prior roadmap rows. GitHub reported push permission. | No push attempted. Publication requires authorization. Architecture and milestone approvals remain pending. |
| 01.1.1 follow-up | Added task records, streamlined startup and reporting, and corrected REV-01 in [README](../README.md). Verified 61 links and matched the proposed baseline to all 18 files. | Documentation only. No authorization for Phase 01.2 or Git publication. |
| SF-BASELINE | Verified the 18-file inventory, 62 internal links, empty index and empty remote before editing. Updated Git rules for verified commits, feature branches and pull requests. | Owner authorized the initial commit and one direct push to create `main` on the empty remote. Architecture decisions and SF-012 remain pending. |
| SF-012 | Authorized read-only checks confirmed Node 24.22.3, npm 11.19.1, pnpm 11.25.0, Docker Engine and registry metadata access. | Missing full JDK, JAVA_HOME and Maven prompted SF-012.1. No project build or image pull. |
| SF-012.1 | Installed checksum-verified Temurin 21.0.13.1+2 and Maven 3.9.16 outside Git. Verified fresh shell settings, Java 21 compilation, Maven Central access, packaging and JAR execution. | Owner authorized workspace setup only. The Maven Wrapper and project integration remain untested. Phase 01.3 has not started. |
| SF-013 | Implemented the Next.js 16 frontend with strict TypeScript, Tailwind CSS and pnpm. Frozen install, lint, type checks, production build and both HTTP smoke checks passed. Repeated the build from a clean offline installation. | Authorized for frontend foundation only. Phase 01.4 remains pending. |
| SF-013 closing verification | Added the missing tab icon. Chromium verified Khmer rendering and layout at five viewport sizes. All 14 dependency pins matched. Build and audit passed. | Owner authorized a feature branch and PR for review. No merge or SF-014 work. |
| SF-013 merge | PR #1 merged at `5ccc80a`. Local and remote main matched. | Owner authorized merge after local checks. No GitHub CI was configured. |
| SF-014 | Spring Boot 4.2.1, Java 21 and Maven Wrapper 3.3.4 with Maven 3.9.16. Clean and cached offline builds each passed five HTTP tests. The executable JAR returned only the overall health status. | Owner authorized backend setup and verification. No blocking issues. Review pending, no Phase 01.5 work. |
| SF-014 closing verification | Clean build passed all five tests. The packaged JAR returned HTTP 200 with `{"status":"UP"}` at `/actuator/health` and HTTP 404 on eight other paths. | Owner authorized feature branch publication and a PR to `main`. Review pending. No merge or SF-015 work. |
| SF-014 merge | PR #2 merged at `e501e50`. Local and remote `main` matched. | Owner authorized the merge after local checks. GitHub had no configured checks. |
| SF-015 | Verified the baseline and both merges. Both builds, five backend tests and three paired page and health checks passed. The static page has no API client. Browser reads across ports are restricted. | Owner authorized the integration review. No local blocker. |
| SF-015 closing verification | Recorded the [U1 engineering baseline](../docs/DECISIONS.md#u1-integration-review) and resolved REV-09. Lint, type checks, both builds, all five tests and three paired HTTP checks passed again. | On 2026-12-25 the owner accepted the U1 recommendations and authorized closing verification, a feature branch push and a PR to `main`. No merge or Phase 02 work. |
| SF-015 merge | PR #3 merged at `79e971c` after the local checks passed. Local and remote `main` matched. | Owner authorized the merge. GitHub had no configured checks. |
| SF-020 | Compose started PostgreSQL 17.12 on loopback. Authentication, negative health and [isolated persistence checks](../docs/TESTING.md#local-postgresql) passed. | Owner authorized local infrastructure. [Image findings](../docs/DEPLOYMENT.md#image-review) remain open for review. No Phase 03 work. |
| SF-020 closing verification | Health, passwordless connection denial and persistence passed again. A fresh Trivy scan reproduced 1 critical and 32 high package findings. | Owner authorized a feature branch push and PR. Image review remains open. No merge or Phase 03 work. |
| SF-020 merge | PR #4 merged at `ab2bbd0`. Local and remote `main` matched. | Owner authorized the merge. The PostgreSQL image findings remain open. |
| SF-030 | Verified local Keycloak login, PKCE, token validation, expiry, refresh rotation, logout and revocation. Maven passed 23 tests. Chromium verified Spring session rotation, CSRF, Secure HttpOnly SameSite cookies, concurrent refresh, idle expiry and SSO logout. | Owner approved [U2](../docs/DECISIONS.md#u2-browser-session-evaluation) and PR submission. Open [image findings](../docs/DEPLOYMENT.md#local-keycloak) remain open. No Phase 04 work. |
| SF-030 merge | PR #5 merged at `e574a05`. Local and remote main matched. | Owner approved the merge. Image findings remain open. |
| SF-040 | Verified the [role matrix](../docs/DECISIONS.md#u3-school-permissions) and [RLS](../docs/DECISIONS.md#u4-school-isolation) locally. Maven passed 36 tests. Chromium, Keycloak and PostgreSQL verified membership and grant revocation, relationship checks, school switching, composite keys, missing context and connection reuse. | Owner approved SF-040, U3 and U4. Local verification only. Review pending. Phase 05 has not started. |
| SF-040 closing verification | Repeated Maven clean verification (36 passed, none skipped) and the PostgreSQL and Keycloak access suite. Six-role checks, revocation, restricted writes and school isolation passed. | Owner authorized feature publication and PR review only. |
| SF-040 final review and merge | [PR #6](https://github.com/itdevley-blip/salaflow/pull/6) merged at `245d0501aa6297cb74765415b94be58ab913ae18`. The merge tree matched reviewed HEAD `6862906`. Local and remote main synchronized. Maven passed 36 tests. Authentication and persistence regressions passed. A separate HikariCP check verified 80 decisions across four threads on one connection. The restricted login could not bypass RLS. | Owner approved the merge after HEAD and readiness checks. No GitHub CI checks were reported. Phase 04 complete for local scope. [Production blockers](../PROJECT_STATUS.md#open-decisions-and-production-blockers) remain open. SF-050 is planned only. |
| SF-040 documentation and SF-050 planning | [PR #7](https://github.com/itdevley-blip/salaflow/pull/7) merged at `818f93ce299487a84d4213a1e8de715dfcf0d336`. Local and remote main matched. Verified the tree against reviewed HEAD `0d86073`. Inspected the frontend and documented missing user and school context contracts. | Owner authorized the documentation merge and task split only. SF-050A through C await visual approval. All production blockers remain open. |

## Review findings

REV-01 is resolved. The README distinguishes report review from final documentation approval. U1 resolved REV-09. U2 resolved REV-04. U3 resolved REV-02 and REV-03. U4 resolved REV-05. REV-06 through REV-08 remain open under the [decision register](../docs/DECISIONS.md) and [roadmap](../docs/ROADMAP.md).

| Finding | Question to settle | Review point |
| --- | --- | --- |
| REV-02 | How can platform operators provision a school without implicit access to school records? | Approved under [U3](../docs/DECISIONS.md#u3-school-permissions) |
| REV-03 | Which actions and resources can each of the six roles access? | Approved under [U3](../docs/DECISIONS.md#u3-school-permissions) |
| REV-04 | How will Auth.js, sessions, renewal and revocation work? | [SF-030 comparison](../docs/DECISIONS.md#u2-browser-session-evaluation) verified the local flow. Owner approved U2, with Spring-managed sessions and Auth.js deferred. |
| REV-05 | Should PostgreSQL RLS supplement backend enforcement? | Approved under [U4](../docs/DECISIONS.md#u4-school-isolation) |
| REV-06 | Is attendance recorded per day or per session? | U5, before Phase 10 |
| REV-07 | How are marks calculated, published and made visible to guardians? | U3 checks release flags. U5 publication rules are pending for Phases 11–12. |
| REV-08 | Which retention, deletion, hosting and recovery rules apply? | U6, before real data or deployment |
| REV-09 | How should the initial documentation commit relate to the later foundation integration review? | Resolved under U1. The documentation baseline and SF-015 review remain separate milestones. |

## Initial documentation baseline

SF-BASELINE published the 18-file root commit `356ea86` under one-time authorization. SF-015 confirmed all 18 paths remain among 36 tracked files at `e501e50`. The first-parent history follows `356ea86` → `5ccc80a` (PR #1) → `e501e50` (PR #2). Each merge tree matched its reviewed feature commit. The integration review grants no further direct push permission.
