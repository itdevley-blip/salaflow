# Decision register

## How to read this register

**Proposed** means a candidate for review. **Approved** requires explicit project owner acceptance with evidence. **Implemented** means the named artifact or behavior exists. **Verified** requires a recorded check and outcome for that specific claim. **Unresolved** means a choice is still open. Approval, implementation and verification are independent facts.

The owner approved the [U1 engineering baseline](#u1-integration-review) during SF-015. The wider product architecture and milestones still need separate approval. See [project status](../PROJECT_STATUS.md) for observed implementation and verification.

## Proposed baseline

| ID | Proposal | Reason and trade-off |
| --- | --- | --- |
| P1 | Deliver the [MVP](PRD.md) in Khmer and English through the school pilot. Defer LMS, advanced timetable, interactive teaching tools, AI, mobile applications and billing. | Exercise a complete academic workflow before widening scope. |
| P2 | One monorepo, separate Next.js 16 frontend and Java 21 Spring Boot modular monolith, Clean Architecture and API-first REST with OpenAPI. | Keep releases coordinated and operations simple. Module boundaries need active review. |
| P3 | Shared PostgreSQL database and shared schema, `school_id` on tenant records, scoped constraints and queries, Flyway migrations. | Reduces schema administration. A missed filter can affect many schools, so require cross-tenant tests. |
| P4 | Keycloak with OpenID Connect and JWT, Spring Security, backend RBAC and school membership checks. | Separate identity from school permissions. Membership changes must take effect reliably. |
| P5 | Docker Compose locally, GitHub and Jenkins for delivery, Google Cloud as the hosting candidate. | Reproducible service setup requires registry access, access controls and cost review. |

SF-020 implements the local PostgreSQL and Docker Compose portions of P3 and P5. The [pinned image](../compose.yaml) keeps local installations reproducible and requires explicit [security and upgrade review](DEPLOYMENT.md#image-review). The tenant schema, Flyway adoption and delivery platform remain proposed.

The [architecture](ARCHITECTURE.md) details the proposed stack. Microservices, Kafka, Redis and Kubernetes are deferred. Require evidence before adding Zustand, Terraform or Ansible.

## Unresolved decisions

| ID | Question | Evidence needed before selection |
| --- | --- | --- |
| U3 | Which grants, membership changes, guardian relationships and exceptional platform access are permitted? | Role and resource matrix with denial examples before Phase 04 enforcement. |
| U4 | Should PostgreSQL RLS supplement application checks? | Evaluate connection pool isolation, privileged jobs, migrations and test coverage before adopting a tenant policy in Phase 04. |
| U5 | How are enrollment dates, attendance units, grading, report release and localized dates defined? | School-reviewed examples and edge cases before each affected domain phase. |
| U6 | Which hosting region, data retention rules, recovery objectives and pilot release controls apply? | Owner review of privacy obligations, costs and recovery evidence before handling real data or deploying. |

For each resolution, retain the ID and record the selected option, alternatives, rationale, consequences, owner approval reference and date. Link implementation and verification evidence separately. Update affected documents and the [roadmap](ROADMAP.md) when scope changes.

## U1 integration review

**Approved on 2026-12-25.** The owner accepted the U1 recommendations when authorizing [SF-015 closing verification](../tasks/HISTORY.md#verified-milestones). This resolves REV-09. The [combined checks](TESTING.md#combined-foundation-check) verified local compatibility on Linux at `e501e50`.

| Choice | Evidence | Approved decision and trade-off |
| --- | --- | --- |
| Tool versions | The [frontend manifest](../frontend/package.json) permits Node `^22.13.0 \|\| >=24`. Only Node 24.22.3 was tested with pnpm 11.25.0, Next.js 16.5.3, React 19.3.1, TypeScript 6.0.3 and Tailwind CSS 4.3.5. [Spring Boot 4.2.1](../backend/pom.xml) ran on Temurin 21.0.13.1+2 with [Wrapper 3.3.4 and Maven 3.9.16](../backend/.mvn/wrapper/maven-wrapper.properties). | Use Node 24 and JDK 21 as the supported lines, test patch updates and keep the exact package and wrapper pins. Supporting the wider Node range would require additional test runs. |
| Repository layout | Both applications built independently from the same checkout. | Keep `frontend/` and `backend/` with their own build tools. Keep shared documentation at the root and in `docs/` and `tasks/`. Defer a root build orchestrator or shared package until duplication warrants it. |
| Local integration | Ports 3000 and 8090 coexist. Node could read health. Responses to requests with the frontend origin lacked CORS permission. | Run separate processes and check both together. Before the first browser API call, review same-origin routing versus explicit allowed origins alongside [session design](SECURITY.md) under U2. The former adds routing work and the latter requires careful origin and credential controls. |
| Git workflow and REV-09 | `356ea86` is the documentation baseline. PRs #1 and #2 added the frontend and backend. GitHub reported no branch protection or required checks on `main`. | Keep the integration review separate from the initial publication. Retain task branches and reviewed PRs to `main`. Favor merge commits for traceability over a linear history. Consider requiring passing checks when CI exists. |

The [Git rules](../AGENTS.md#git-workflow) continue to apply. The [history](../tasks/HISTORY.md) records the one-time publication and the two separately authorized merges.

## U2 browser session evaluation

**Approved by the owner during SF-030 closing verification (REV-04).** Spring Security owns server-side sessions. Route browser operations through the same origin, use Secure HttpOnly cookies and defer Auth.js. The [local implementation](SECURITY.md#local-token-verification) uses Spring's OAuth2 client starter (Apache 2.0, version managed by Boot) for OIDC, PKCE and token renewal. Production session infrastructure remains out of scope.

| Option | Benefits | Limits and work required |
| --- | --- | --- |
| Auth.js in Next.js with Keycloak | The [Keycloak provider](https://authjs.dev/getting-started/providers/keycloak) supports the Next.js entry point. A database session could keep provider tokens on the server. | Requires a trusted server-side token store, guarded server routes, [refresh rotation](https://authjs.dev/guides/refresh-token-rotation), coordinated logout at both layers and a second runtime handling identity. A local sign-out alone can leave Keycloak SSO active. |
| Spring Security as the browser-facing backend | Keeps tokens and refresh logic behind one backend boundary. Same-origin routing can avoid exposing bearer tokens to JavaScript. | Requires routing, a protected session store, CSRF checks, token renewal and explicit provider logout. Introspection adds latency and depends on Keycloak availability. |
| Browser PKCE client | Direct sign-in with fewer server components. | Exposes tokens to browser scripts, needs restrictive cross-origin policy and complicates renewal across tabs. The verification client's in-memory handling is not a browser storage strategy. |

On 2026-12-26 the npm manifests for `next-auth` 4.24.15 (stable) and 5.0.0-beta.32 both declared support for Next.js 16 and React 19. This was a compatibility and design review. Auth.js was neither installed nor runtime-tested.

Rotate the session ID on sign-in, enforce CSRF protection and serialize refresh per session. Clear inactive sessions on validation or renewal failure. End provider SSO on explicit logout and invalidate the application session even if the provider is unavailable. School authorization remains separate.
