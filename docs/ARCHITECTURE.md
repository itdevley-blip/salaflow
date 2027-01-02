# Proposed architecture

**Status — foundations implemented, wider architecture proposed.** SF-013 provides the Next.js 16, TypeScript and Tailwind CSS frontend in `frontend/` using pnpm. SF-014 provides a separate Spring Boot Web MVC application with Java 21 and Maven Wrapper in `backend/`. Only its operational health check is public by default. SF-030 adds a [local authentication probe](API.md#local-authentication-probe) behind an opt-in Spring profile. SF-020 runs [local PostgreSQL](DEPLOYMENT.md#local-postgresql) independently. SF-040 connects the backend only in an opt-in local access profile. The frontend remains independent. See the [decision register](DECISIONS.md) for pending choices and the [MVP](PRD.md) for future product requirements.

## Application boundaries

| Area | Proposed baseline | Responsibility |
| --- | --- | --- |
| Frontend | Next.js 16, TypeScript, Tailwind CSS, shadcn/ui | Render localized, accessible workflows. Use React Hook Form and Zod for form feedback and TanStack Query for server state. Introduce Zustand only for a demonstrated shared client state need. |
| Backend | Java 21 JDK, Spring Boot, Spring Security, Maven Wrapper | Run a modular monolith. Own authorization, validation, business rules and transactions. |
| API | REST API, OpenAPI / Swagger | Work API-first. Agree request, response, failure and access contracts before integrating clients. |
| Identity | Keycloak, OAuth2 / OpenID Connect, JWT | Delegate authentication to the identity provider. Validate access tokens and enforce RBAC and school membership authorization in the backend. |
| Persistence | PostgreSQL, Flyway | Store relational records and version schema changes. Redis requires a demonstrated need and separate review. |
| Delivery | Docker, Docker Compose, GitHub, Jenkins, Google Cloud | Plan local services, source control, automated checks and hosting. See [deployment](DEPLOYMENT.md). |

## Modular monolith and Clean Architecture

The [backend entry point](../backend/src/main/java/com/salaflow/SalaFlowApplication.java) sits at the `com.salaflow` component scan root. Keep bootstrap code there. Introduce each domain in its own child package when its phase is authorized. Actuator provides the health check without a domain module.

Group backend behavior by domain. Identity and membership determine access. School and academic settings define the academic context. Teacher and student records support assignments and enrollment. Attendance and assessment consume those facts. Reporting reads authorized results. Later LMS and classroom tools should preserve these boundaries.

Within each module, domain rules depend only on domain concepts. Application use cases coordinate those rules through interfaces. Web, identity and database adapters implement the external interactions. Keep framework types and persistence entities out of public module contracts. Each module owns its writes. Review cross-module operations for transaction integrity and avoid direct updates to another module's tables.

## Example request path

1. The frontend requests a class roster for the selected school under the [API contract](API.md).
2. The backend validates identity, verifies membership and checks the teacher's assignment. The selected school expresses intent only.
3. The attendance use case asks enrollment for eligible students in the same school and period. A write rechecks permissions and eligibility before saving.
4. PostgreSQL constraints reject cross-school references. A successful change produces an audit record. The client refreshes the relevant school-scoped data.

## Tenancy and scale

The proposed multi-tenant SaaS model uses a shared PostgreSQL database and shared schema. Tenant-owned records carry `school_id`. Scope queries and enforce [database constraints](DATABASE.md) even for reports and administrative work. Require cross-tenant authorization tests. The approved [U4 controls](DECISIONS.md#u4-school-isolation) require PostgreSQL RLS in addition to scoped queries.

[U2](DECISIONS.md#u2-browser-session-evaluation) approves Spring-managed browser sessions and same-origin routing. Auth.js is deferred. Defer microservices, Kafka, Redis and Kubernetes until measured constraints justify a change. Terraform and Ansible also require a clear operational need. None of these are MVP prerequisites.
