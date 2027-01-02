# REST API design guidance

The proposed business API will use REST, OpenAPI and Swagger tooling. By default Spring Boot exposes only the Actuator operation `GET /actuator/health`. It returns HTTP 200 with `{"status":"UP"}` when healthy. Component names and diagnostic details are hidden. Discovery and other management routes are not exposed. No product endpoints or OpenAPI schemas exist yet.

## Local authentication probe

In the `keycloak-local` Spring profile, `GET /api/auth/status` accepts an active SalaFlow access token in the Authorization Bearer header. It returns HTTP 200 with only `{"authenticated":true}`. A missing or rejected token receives HTTP 401 with a Bearer challenge. It never returns claims, permissions, cookies or school data. In the default profile this path returns 404. It grants no authority over school operations.

The same profile serves a browser check at `GET /auth/`. Sign-in starts at `/auth/login/keycloak` and returns to `/auth/callback/keycloak`. Use the form on the page for `POST /auth/logout`. Missing or invalid CSRF tokens receive 403. These routes are separate from the stateless bearer probe.

## Local school access

With both `keycloak-local` and `school-local`, the authenticated Spring browser session can check `GET /auth/access/provision` or `GET /auth/access/{school}/{action}/{target}`. Use canonical UUIDs and an exact [school action](DECISIONS.md#u3-school-permissions). These endpoints return an empty 204 on authorization. They confer no grant, change no records and return no school data.

Expect 401 without an active session, 400 for invalid action or identifier, and the same 404 for denied or unknown resources. Database failures return 503. Controller errors include only a stable code and a random correlation ID. The security filter can reject anonymous requests before the controller with an empty 401.

## Proposed SF-050C browser context

Planning only. The routes below are proposals awaiting review. Neither exists today. The bearer status probe provides only a boolean, the Spring login page returns HTML and the access probes return decisions without user or school data.

| Proposed same-origin GET | Minimum result and rules |
| --- | --- |
| `/api/me` | Validate the current Spring session. Return an opaque user ID, an approved display label and active school choices containing only IDs and display labels. An authenticated user with no active memberships gets an empty list. Platform provisioning alone exposes no schools. |
| `/api/schools/{schoolId}/context` | Recheck the session and active membership. Return the selected school ID, display label and effective navigation capabilities for that school only. Use a non-disclosing 404 for unknown or inaccessible schools. A navigation capability never authorizes a resource operation. |

**Decisions required before integration**

- Agree the source of account and school labels. The [local client](../backend/src/main/java/com/salaflow/auth/BrowserSecurity.java) requests only the openid scope. The [access schema](../backend/db/local/V001__school_access.sql) contains membership IDs without school names. Define a least-privilege, subject-scoped directory lookup for listing memberships before school selection. The existing RLS policy requires a school context. Do not disable it, grant BYPASSRLS or use the bootstrap account.
- Agree the browser origin and routing for Next.js, Spring and the registered Keycloak callback. The local callback currently targets localhost port 8090 and login returns to `/auth/`. Define a fixed dashboard return route and CSRF token delivery for logout. Keep OAuth tokens server-side, retain Secure HttpOnly cookies and avoid Auth.js. Neither proposed GET should change server-side selection.
- Use explicit school selection per request. Treat the requested ID as untrusted. Scope the database transaction under [U4](DECISIONS.md#u4-school-isolation) and enforce [U3](DECISIONS.md#u3-school-permissions) on every protected operation. Define how action grants map to navigation without disclosing restricted records.

**Failure and privacy checks.** Use private, no-store responses. On 401 clear account and tenant state and offer login. On lost membership clear school data and refresh the authorized choices. Handle outages separately from empty results. Discard pending responses from earlier sessions or school selections. Never return raw identity claims, tokens, inaccessible schools or fabricated analytics. Verify two schools, overlapping identifiers, simultaneous tabs and revocation in an existing session.

## Contract review before implementation

For each operation specify its owner, caller, action, school scope, relationship checks and minimum response fields. Define required inputs, writable fields, formats, bounds, pagination, supported filters, response codes and errors. Use synthetic examples. Review breaking changes with consumers and agree a migration path before removing fields.

Use opaque identifiers. Require a school context for school resources and resolve it against current memberships. Read identity from verified authentication. Reject attempts to assign protected fields such as ownership or role through ordinary updates. Return only data required by the caller.

## Illustrative attendance contract

The following routes are proposals for discussion. They assume a class session as the attendance unit, pending [U5](DECISIONS.md).

| Operation | Expected behavior |
| --- | --- |
| `GET /schools/{schoolId}/sessions/{sessionId}/attendance` | Verify access to the school and session. Return only eligible roster entries and their recorded states. Distinguish an empty roster from denied access. |
| `PUT /schools/{schoolId}/sessions/{sessionId}/attendance/{enrollmentId}` | Require edit permission and a valid assignment. Check that the enrollment belongs to this session's class, school and period. Repeating an identical request must not create duplicate attendance. |

Validate an update against the current record version and return a clear conflict if a concurrent edit would be overwritten. Enforce [database integrity](DATABASE.md) and record authorized corrections. Never trust a prior successful roster read as permission to write.

## Failure and privacy contract

Use 400 for malformed input, 401 for missing or invalid authentication, 403 for a denied action on a visible resource and 404 for missing or out-of-scope resources. Use 409 for a conflicting update. Return a stable error code, safe field details when relevant and a correlation identifier. Keep unexpected failures generic. Clients translate messages into Khmer and English.

Test the same operation with mismatched school, session and enrollment identifiers. Verify both response privacy and unchanged stored data. Follow [security requirements](SECURITY.md) for logging and token handling.
