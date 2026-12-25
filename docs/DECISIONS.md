# Decision register

## How to read this register

**Proposed** means a candidate for review. **Approved** requires explicit project owner acceptance with evidence. **Implemented** means the named artifact or behavior exists. **Verified** requires a recorded check and outcome for that specific claim. **Unresolved** means a choice is still open. Approval, implementation and verification are independent facts.

The Phase 01.1 brief authorizes documentation. No product architecture or milestone approval is recorded here. See [project status](../PROJECT_STATUS.md) for observed implementation and verification.

## Proposed baseline

| ID | Proposal | Reason and trade-off |
| --- | --- | --- |
| P1 | Deliver the [MVP](PRD.md) in Khmer and English through the school pilot. Defer LMS, advanced timetable, interactive teaching tools, AI, mobile applications and billing. | Exercise a complete academic workflow before widening scope. |
| P2 | One monorepo, separate Next.js 16 frontend and Java 21 Spring Boot modular monolith, Clean Architecture and API-first REST with OpenAPI. | Keep releases coordinated and operations simple. Module boundaries need active review. |
| P3 | Shared PostgreSQL database and shared schema, `school_id` on tenant records, scoped constraints and queries, Flyway migrations. | Reduces schema administration. A missed filter can affect many schools, so require cross-tenant tests. |
| P4 | Keycloak with OpenID Connect and JWT, Spring Security, backend RBAC and school membership checks. | Separate identity from school permissions. Membership changes must take effect reliably. |
| P5 | Docker Compose locally, GitHub and Jenkins for delivery, Google Cloud as the hosting candidate. | Reproducible service setup requires registry access, access controls and cost review. |

The [architecture](ARCHITECTURE.md) details the proposed stack. Microservices, Kafka, Redis and Kubernetes are deferred. Require evidence before adding Zustand, Terraform or Ansible.

## Unresolved decisions

| ID | Question | Evidence needed before selection |
| --- | --- | --- |
| U1 | Which tool versions, remaining repository layout and integration workflow should be standardized? | The [frontend manifest](../frontend/package.json), [backend POM](../backend/pom.xml) and [Maven Wrapper](../backend/.mvn/wrapper/maven-wrapper.properties) record the working versions for SF-013 and SF-014. Review the remaining choices in Phase 01.5. |
| U2 | How should browser sessions, logout and token renewal work? Should Auth.js participate? | Phase 03 comparison of Keycloak integration options, exposure risks and revocation behavior. |
| U3 | Which grants, membership changes, guardian relationships and exceptional platform access are permitted? | Role and resource matrix with denial examples before Phase 04 enforcement. |
| U4 | Should PostgreSQL RLS supplement application checks? | Evaluate connection pool isolation, privileged jobs, migrations and test coverage before adopting a tenant policy in Phase 04. |
| U5 | How are enrollment dates, attendance units, grading, report release and localized dates defined? | School-reviewed examples and edge cases before each affected domain phase. |
| U6 | Which hosting region, data retention rules, recovery objectives and pilot release controls apply? | Owner review of privacy obligations, costs and recovery evidence before handling real data or deploying. |

For each resolution, retain the ID and record the selected option, alternatives, rationale, consequences, owner approval reference and date. Link implementation and verification evidence separately. Update affected documents and the [roadmap](ROADMAP.md) when scope changes.
