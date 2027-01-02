# REST API design guidance

The proposed business API will use REST, OpenAPI and Swagger tooling. By default Spring Boot exposes only the Actuator operation `GET /actuator/health`. It returns HTTP 200 with `{"status":"UP"}` when healthy. Component names and diagnostic details are hidden. Discovery and other management routes are not exposed. No product endpoints or OpenAPI schemas exist yet.

## Local authentication probe

In the `keycloak-local` Spring profile, `GET /api/auth/status` accepts an active SalaFlow access token in the Authorization Bearer header. It returns HTTP 200 with only `{"authenticated":true}`. A missing or rejected token receives HTTP 401 with a Bearer challenge. It never returns claims, permissions, cookies or school data. In the default profile this path returns 404. It grants no authority over school operations.

The same profile serves a browser check at `GET /auth/`. Sign-in starts at `/auth/login/keycloak` and returns to `/auth/callback/keycloak`. Use the form on the page for `POST /auth/logout`. Missing or invalid CSRF tokens receive 403. These routes are separate from the stateless bearer probe.

## Local school access

With both `keycloak-local` and `school-local`, the authenticated Spring browser session can check `GET /auth/access/provision` or `GET /auth/access/{school}/{action}/{target}`. Use canonical UUIDs and an exact [school action](DECISIONS.md#u3-school-permissions). These endpoints return an empty 204 on authorization. They confer no grant, change no records and return no school data.

Expect 401 without an active session, 400 for invalid action or identifier, and the same 404 for denied or unknown resources. Database failures return 503. Controller errors include only a stable code and a random correlation ID. The security filter can reject anonymous requests before the controller with an empty 401.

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
