# Security and student privacy requirements

These controls are requirements for future implementation and review. No identity provider, access policy, audit system or backup is configured.

## Identity, sessions and permissions

- Use the proposed Keycloak OpenID Connect flow with OAuth2 authorization code and PKCE for interactive sign-in. Validate access token signature, trusted issuer, intended audience, validity period and permitted algorithms. Reject invalid credentials. Keep identity tokens separate from API authorization.
- Minimize token lifetime and browser exposure. Keep tokens out of URLs, persistent browser storage and logs. For cookie sessions require Secure, HttpOnly and appropriate SameSite settings, CSRF protection and rotation on privilege change. Restrict redirects and cross-origin access. Test expiry, logout, renewal and revocation. The session model and Auth.js evaluation remain open in [U2](DECISIONS.md).
- Require HTTPS for deployed traffic. Use least privilege for application, database, pipeline and operator accounts. Separate administrative duties and environments. Store secrets in approved secret management and rotate after suspected exposure.

## School isolation

For every protected operation the backend must authenticate the caller, resolve an active membership, verify the RBAC action and check the resource's school and applicable assignment, ownership or guardian link. Deny missing or ambiguous authorization. Recheck after role changes. Platform administration grants no implicit right to inspect student records.

Scope searches, batch jobs, exports, report counts and any cached results to the same policy. Clear user-specific client state on logout and school changes. Enforce [school-scoped database constraints](DATABASE.md). Check cross-school reads and writes and revoked memberships in integration tests.

## Input and output safety

Allowlist fields and validate identifiers, size, type, ranges and business relationships on the backend. Bind SQL parameters and allowlist sort keys. Encode untrusted content for its output context. Limit abusive requests and export volume. Use [safe API errors](API.md) without stack traces, database details, raw input or evidence that a hidden record exists.

## Handling educational records

Collect only necessary student and guardian data. Restrict contact information, attendance, grades and exports to authorized recipients. Encrypt sensitive stores and backups. Use synthetic data in development, screenshots and tests. Establish retention, correction, access and deletion procedures with the owner before using real records.

Audit authentication failures, permission changes, sensitive exports, attendance corrections and grade edits. Record time, actor reference, school context, action, resource reference, outcome and correlation identifier. Protect the audit trail against tampering and limit access and retention. Exclude tokens, session identifiers, credentials, full request bodies and raw student or guardian details.

## Release and incident checks

Scan dependencies and container images for vulnerabilities and review lockfile changes. Triage findings by exposure and impact, document remediation and retest. Require backup restoration evidence before a pilot. On suspected exposure, contain access, preserve restricted audit evidence, notify the designated owner and verify remediation before resuming affected operations. Agree recovery objectives and handling responsibilities under [U6](DECISIONS.md).
