# Security and student privacy requirements

SF-030 verifies local Spring browser sessions with Keycloak. SF-040 checks school permissions locally. Production hosting, audit storage and backups remain pending.

## Identity, sessions and permissions

- Use the proposed Keycloak OpenID Connect flow with OAuth2 authorization code and PKCE for interactive sign-in. Validate access token signature, trusted issuer, intended audience, validity period and permitted algorithms. Reject invalid credentials. Keep identity tokens separate from API authorization.
- Minimize token lifetime and browser exposure. Keep tokens out of URLs, persistent browser storage and logs. For cookie sessions require Secure, HttpOnly and appropriate SameSite settings, CSRF protection and rotation on privilege change. Restrict redirects and cross-origin access. Test expiry, logout, renewal and revocation. The [U2 evaluation](DECISIONS.md#u2-browser-session-evaluation) records the approved browser design.
- Require HTTPS for deployed traffic. Use least privilege for application, database, pipeline and operator accounts. Separate administrative duties and environments. Store secrets in approved secret management and rotate after suspected exposure.

## Local token verification

The [realm](../infra/keycloak/salaflow-local-realm.json) permits the test client to use authorization code with S256 PKCE and exact loopback redirects. Implicit and password grants are disabled. The test client checks state, ID token signature, issuer, audience, expiry and nonce. It keeps OAuth tokens in process memory. Use no browser traces, HAR captures or HTTP debug logs during the run.

Spring Security validates RS256 signatures with the fixed realm key set, issuer, timestamps (required expiry), API audience, token type, authorized client and subject. It then requires active [introspection](../backend/src/main/java/com/salaflow/auth/AccessTokens.java) for that subject. This catches logout and revocation before local expiry, at the cost of a provider round trip per request. The bearer probe has no cookie session or browser CORS grant and only confirms identity.

The original local browser check and callback share the Spring origin. The opt-in [dashboard flow](API.md#sf-050c-browser-context) instead uses fixed local Next.js rewrites for login, callback, logout and the two context endpoints. Use a loopback production build, never record callback URLs or response bodies, and keep the masked CSRF value in memory only. OAuth tokens stay in the server session. Chromium permits Secure cookies on localhost over HTTP. Cookies are shared across ports, so use only trusted loopback services and keep Keycloak on 127.0.0.1. Require HTTPS and a dedicated host outside local testing. The opaque host-only cookie uses HttpOnly, Secure and SameSite=Lax. Spring rotates its ID after login. The default idle limit is ten minutes. Idle expiry ends local access but an active provider session can still allow SSO. Explicit CSRF-protected logout sends the refresh credential directly to Keycloak and reports unconfirmed provider logout separately.

## School isolation

The [access matrix](DECISIONS.md#u3-school-permissions) applies to the [local decision probe](API.md#local-school-access). The server validates the current Keycloak session and uses its subject in the one configured realm. It ignores client role assertions. Each decision reads live grants, relationships and release flags in one statement. A success is never a reusable authorization token. Future business operations must enforce their own checks within the transaction that accesses the resource. A second issuer would require issuer-scoped identity keys.

For every protected operation the backend must authenticate the caller, resolve an active membership, verify the RBAC action and check the resource's school and applicable assignment, ownership or guardian link. Deny missing or ambiguous authorization. Recheck after role changes. Platform administration grants no implicit right to inspect student records.

Scope searches, batch jobs, exports, report counts and any cached results to the same policy. Clear user-specific client state on logout and school changes. Enforce [school-scoped database constraints](DATABASE.md). Check cross-school reads and writes and revoked memberships in integration tests.

## Input and output safety

Allowlist fields and validate identifiers, size, type, ranges and business relationships on the backend. Bind SQL parameters and allowlist sort keys. Encode untrusted content for its output context. Limit abusive requests and export volume. Use [safe API errors](API.md) without stack traces, database details, raw input or evidence that a hidden record exists.

## Handling educational records

Collect only necessary student and guardian data. Restrict contact information, attendance, grades and exports to authorized recipients. Encrypt sensitive stores and backups. Use synthetic data in development, screenshots and tests. Establish retention, correction, access and deletion procedures with the owner before using real records.

Audit authentication failures, permission changes, sensitive exports, attendance corrections and grade edits. Record time, actor reference, school context, action, resource reference, outcome and correlation identifier. Protect the audit trail against tampering and limit access and retention. Exclude tokens, session identifiers, credentials, full request bodies and raw student or guardian details.

## Release and incident checks

Scan dependencies and container images for vulnerabilities and review lockfile changes. Triage findings by exposure and impact, document remediation and retest. Require backup restoration evidence before a pilot. On suspected exposure, contain access, preserve restricted audit evidence, notify the designated owner and verify remediation before resuming affected operations. Agree recovery objectives and handling responsibilities under [U6](DECISIONS.md).
